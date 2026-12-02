package com.interntrack.notifications.service;

import com.interntrack.notifications.config.NotificationProperties;
import com.interntrack.notifications.dto.EmailNotificationRequest;
import com.interntrack.notifications.dto.EmailNotificationResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class EmailNotificationService {

    private static final Logger log =
            LoggerFactory.getLogger(EmailNotificationService.class);

    private final JavaMailSender mailSender;
    private final NotificationProperties properties;

    public EmailNotificationService(
            JavaMailSender mailSender,
            NotificationProperties properties) {

        this.mailSender = mailSender;
        this.properties = properties;
    }

    public EmailNotificationResponse send(EmailNotificationRequest request) {
        String recipient = request.getRecipient().trim();
        String from = properties.getMailFrom();

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(from);
        message.setTo(recipient);
        message.setSubject(request.getSubject().trim());
        message.setText(request.getMessage());

        try {
            mailSender.send(message);
            log.info("Email sent to {}", maskEmail(recipient));
            return new EmailNotificationResponse(
                    true,
                    "Email sent successfully",
                    recipient,
                    Instant.now());
        } catch (MailException ex) {
            log.error("Failed to send email to {}: {}", maskEmail(recipient), ex.getMessage());
            throw ex;
        }
    }

    private String maskEmail(String email) {
        int at = email.indexOf('@');
        if (at <= 1) {
            return "***";
        }
        return email.charAt(0) + "***" + email.substring(at);
    }
}
