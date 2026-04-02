package com.datashieldsec.datashieldsec.admin;

import java.io.ByteArrayOutputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.time.Instant;
import java.util.Base64;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import org.springframework.stereotype.Service;

@Service
public class AdminMfaService {

    private static final int TIME_STEP_SECONDS = 30;
    private static final int CODE_DIGITS = 6;
    private static final int WINDOW = 1;
    private static final String BASE32_ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZ234567";

    private final AdminMfaProperties adminMfaProperties;

    public AdminMfaService(AdminMfaProperties adminMfaProperties) {
        this.adminMfaProperties = adminMfaProperties;
    }

    public boolean isEnabled() {
        return adminMfaProperties.isEnabled() && !isBlank(adminMfaProperties.getSecret());
    }

    public boolean verifyCode(String code) {
        if (!isEnabled() || code == null || !code.matches("\\d{6}")) {
            return false;
        }

        byte[] secret = decodeBase32(adminMfaProperties.getSecret());
        long currentCounter = Instant.now().getEpochSecond() / TIME_STEP_SECONDS;

        for (long offset = -WINDOW; offset <= WINDOW; offset++) {
            if (generateTotp(secret, currentCounter + offset).equals(code)) {
                return true;
            }
        }

        return false;
    }

    public String getSecret() {
        return adminMfaProperties.getSecret();
    }

    public String getManualEntryKey() {
        return groupSecret(adminMfaProperties.getSecret());
    }

    public String getOtpAuthUri() {
        String issuer = encode(adminMfaProperties.getIssuer());
        String accountName = encode(adminMfaProperties.getAccountName());
        String label = encode(adminMfaProperties.getIssuer() + ":" + adminMfaProperties.getAccountName());

        return "otpauth://totp/" + label
                + "?secret=" + adminMfaProperties.getSecret()
                + "&issuer=" + issuer
                + "&algorithm=SHA1"
                + "&digits=" + CODE_DIGITS
                + "&period=" + TIME_STEP_SECONDS;
    }

    public String getQrCodeDataUri() {
        if (!isEnabled()) {
            return null;
        }

        try {
            BitMatrix matrix = new MultiFormatWriter().encode(
                    getOtpAuthUri(),
                    BarcodeFormat.QR_CODE,
                    280,
                    280,
                    java.util.Map.of(EncodeHintType.MARGIN, 1)
            );

            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            MatrixToImageWriter.writeToStream(matrix, "PNG", outputStream);
            return "data:image/png;base64," + Base64.getEncoder().encodeToString(outputStream.toByteArray());
        } catch (Exception ex) {
            throw new IllegalStateException("Unable to generate MFA QR code.", ex);
        }
    }

    private String generateTotp(byte[] secret, long counter) {
        byte[] counterBytes = new byte[8];
        long value = counter;
        for (int i = 7; i >= 0; i--) {
            counterBytes[i] = (byte) (value & 0xFF);
            value >>= 8;
        }

        try {
            Mac mac = Mac.getInstance("HmacSHA1");
            mac.init(new SecretKeySpec(secret, "HmacSHA1"));
            byte[] hmac = mac.doFinal(counterBytes);
            int offset = hmac[hmac.length - 1] & 0x0F;
            int binary = ((hmac[offset] & 0x7F) << 24)
                    | ((hmac[offset + 1] & 0xFF) << 16)
                    | ((hmac[offset + 2] & 0xFF) << 8)
                    | (hmac[offset + 3] & 0xFF);
            int otp = binary % 1_000_000;
            return String.format("%06d", otp);
        } catch (GeneralSecurityException ex) {
            throw new IllegalStateException("Unable to verify MFA code.", ex);
        }
    }

    private byte[] decodeBase32(String value) {
        String normalized = value == null ? "" : value.replace(" ", "").replace("=", "").toUpperCase();
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        int buffer = 0;
        int bitsLeft = 0;

        for (char current : normalized.toCharArray()) {
            int index = BASE32_ALPHABET.indexOf(current);
            if (index < 0) {
                continue;
            }

            buffer = (buffer << 5) | index;
            bitsLeft += 5;

            if (bitsLeft >= 8) {
                outputStream.write((buffer >> (bitsLeft - 8)) & 0xFF);
                bitsLeft -= 8;
            }
        }

        return outputStream.toByteArray();
    }

    private String groupSecret(String value) {
        if (isBlank(value)) {
            return "";
        }

        String normalized = value.replace(" ", "");
        StringBuilder builder = new StringBuilder();

        for (int i = 0; i < normalized.length(); i++) {
            if (i > 0 && i % 4 == 0) {
                builder.append(' ');
            }
            builder.append(normalized.charAt(i));
        }

        return builder.toString();
    }

    private String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
