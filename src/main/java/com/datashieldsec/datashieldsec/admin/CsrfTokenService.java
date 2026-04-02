package com.datashieldsec.datashieldsec.admin;

import java.security.SecureRandom;
import java.util.Base64;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Service;

@Service
public class CsrfTokenService {

    private static final SecureRandom RANDOM = new SecureRandom();

    public String ensureToken(HttpSession session) {
        Object existing = session.getAttribute(AdminSession.CSRF_TOKEN_KEY);
        if (existing instanceof String token && !token.isBlank()) {
            return token;
        }

        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        session.setAttribute(AdminSession.CSRF_TOKEN_KEY, token);
        return token;
    }

    public boolean isValid(HttpSession session, String submittedToken) {
        if (session == null || submittedToken == null || submittedToken.isBlank()) {
            return false;
        }

        Object sessionToken = session.getAttribute(AdminSession.CSRF_TOKEN_KEY);
        return sessionToken instanceof String token && token.equals(submittedToken);
    }
}
