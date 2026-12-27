package com.gio.secureops.notification;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class FakeEmailSender implements EmailSender {
    
    private static final Logger log =
        LoggerFactory.getLogger(FakeEmailSender.class);

    @Override
    public void send(EmailMessage message) {
        log.info("Fake email sent: to={}, subject={}",
            message.to(),
            message.subject()
        );

        log.info("Fake email body: \n{}", message.body());
    }
}
