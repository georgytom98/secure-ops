package com.gio.secureops.order;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import com.gio.secureops.notification.EmailMessage;
import com.gio.secureops.notification.EmailSender;

@Service
public class OrderNotificationService {
    
    private static final Logger log =
        LoggerFactory.getLogger(OrderNotificationService.class);

    private final EmailSender emailSender;
    private final String orderNotificationRecipient;

    public OrderNotificationService(
        EmailSender emailSender,
        @Value("${app.email.order-notifications-to:customer@example.com}")
        String orderNotificationRecipient
    ) {
        this.emailSender = emailSender;
        this.orderNotificationRecipient = orderNotificationRecipient;
    }

    @Async("notificationTaskExecutor")
    public void sendOrderPlacedNotification(OrderPlacedEvent event) {
        try {
            log.info("Async order notification started: orderId={}", event.orderId());

            simulateSlowNotification();

            EmailMessage message = buildOrderPlacedEmail(event);
            emailSender.send(message);
            
            log.info("Async order notifcation completed: orderId={}, totalAmount={}",
                event.orderId(),
                event.totalAmount()
            );
        } catch (Exception ex) {
            log.error("Async order notification failed: orderId={}",
                event.orderId(),
                ex
            );
        }   
    }

    private EmailMessage buildOrderPlacedEmail(OrderPlacedEvent event) {
        String subject = "Order placed: #" + event.orderId();

        String body = """
            Hello,

            Your order was placed successfully.

            Order ID: %d
            Item count: %d
            Total amount: %s
            Occurred at: %s

            Thank you.
            """.formatted(
            event.orderId(),
            event.itemCount(),
            event.totalAmount(),
            event.occurredAt()
        );

        return new EmailMessage(
            orderNotificationRecipient,
            subject,
            body
        );
    }

    private void simulateSlowNotification() throws InterruptedException {
        Thread.sleep(2000);
    }
}
