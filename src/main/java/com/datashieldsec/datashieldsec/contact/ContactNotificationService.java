package com.datashieldsec.datashieldsec.contact;

import java.time.format.DateTimeFormatter;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.lang.Nullable;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
public class ContactNotificationService {

    private static final Logger LOGGER = LoggerFactory.getLogger(ContactNotificationService.class);
    private static final DateTimeFormatter TIMESTAMP_FORMAT =
            DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a");

    private final @Nullable JavaMailSender javaMailSender;
    private final ContactNotificationProperties contactNotificationProperties;

    public ContactNotificationService(
            @Nullable JavaMailSender javaMailSender,
            ContactNotificationProperties contactNotificationProperties
    ) {
        this.javaMailSender = javaMailSender;
        this.contactNotificationProperties = contactNotificationProperties;
    }

    public void sendAdminNotification(ContactInquiry inquiry) {
        if (!contactNotificationProperties.isNotificationsEnabled()) {
            return;
        }

        if (javaMailSender == null) {
            LOGGER.warn("Contact email notification skipped because JavaMailSender is not available.");
            return;
        }

        if (isBlank(contactNotificationProperties.getNotificationTo())) {
            LOGGER.warn("Contact email notification skipped because app.mail.notification-to is not configured.");
            return;
        }

        try {
            MimeMessage message = javaMailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, false, "UTF-8");

            helper.setTo(contactNotificationProperties.getNotificationTo().trim());
            helper.setReplyTo(inquiry.getEmail(), inquiry.getFullName());
            helper.setSubject("New Contact Inquiry from " + inquiry.getFullName());
            helper.setText(buildEmailBody(inquiry), false);

            javaMailSender.send(message);
        } catch (MessagingException ex) {
            LOGGER.error("Failed to send contact notification email.", ex);
        } catch (Exception ex) {
            LOGGER.error("Unexpected error while sending contact notification email.", ex);
        }
    }

    private String buildEmailBody(ContactInquiry inquiry) {
        String company = isBlank(inquiry.getCompany()) ? "-" : inquiry.getCompany();

        return """
                A new contact inquiry was submitted from the website.

                Full Name: %s
                Email: %s
                Company: %s
                Submitted At: %s

                Message:
                %s
                """.formatted(
                inquiry.getFullName(),
                inquiry.getEmail(),
                company,
                TIMESTAMP_FORMAT.format(inquiry.getCreatedAt()),
                inquiry.getMessage()
        );
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
