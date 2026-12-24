package com.gio.secureops.order;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class OrderPlacedEventListener {

    private static final Logger log =
        LoggerFactory.getLogger(OrderPlacedEventListener.class);
    
    private final OrderNotificationService orderNotificationService;

    public OrderPlacedEventListener(OrderNotificationService orderNotificationService) {
        this.orderNotificationService = orderNotificationService;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleOrderPlacedEvent(OrderPlacedEvent event) {
        log.info("OrderPlacedEvent received after commit: orderId={}",
            event.orderId()
        );

        orderNotificationService.sendOrderPlacedNotification(event);
    }
}
