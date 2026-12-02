package com.interntrack.notifications.dto;

import java.time.Instant;

public class EmailNotificationResponse {

    private boolean success;
    private String message;
    private String recipient;
    private Instant sentAt;

    public EmailNotificationResponse() {
    }

    public EmailNotificationResponse(
            boolean success,
            String message,
            String recipient,
            Instant sentAt) {

        this.success = success;
        this.message = message;
        this.recipient = recipient;
        this.sentAt = sentAt;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getRecipient() {
        return recipient;
    }

    public void setRecipient(String recipient) {
        this.recipient = recipient;
    }

    public Instant getSentAt() {
        return sentAt;
    }

    public void setSentAt(Instant sentAt) {
        this.sentAt = sentAt;
    }
}
