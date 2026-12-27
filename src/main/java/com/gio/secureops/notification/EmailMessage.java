package com.gio.secureops.notification;

public record EmailMessage(
    String to,
    String subject,
    String body
) {
    public EmailMessage {
        if (to == null || to.isBlank()) {
            throw new IllegalArgumentException("Email recipient must not be blank");
        }

        if (subject == null || subject.isBlank()) {
            throw new IllegalArgumentException("Email subject must not be blank");
        }

        if (body == null || body.isBlank()) {
            throw new IllegalArgumentException("Email body must not be blank");
        }
    }
}
