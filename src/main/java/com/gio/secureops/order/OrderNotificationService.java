package com.gio.secureops.order;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class OrderNotificationService {
    
    private static final Logger log =
        LoggerFactory.getLogger(OrderNotificationService.class);

    @Async("notificationTaskExecutor")
    public void sendOrderPlacedNotification(OrderPlacedEvent event) {
        try {
            log.info("Async order notification started: orderId={}", event.orderId());

            simulateSlowNotification();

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

    private void simulateSlowNotification() throws InterruptedException {
        Thread.sleep(2000);
    }
}
