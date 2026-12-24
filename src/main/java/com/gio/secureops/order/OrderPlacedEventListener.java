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
    
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleOrderPlacedEvent(OrderPlacedEvent event) {
        log.info("OrderPlacedEvent handled after commit: orderId={}, itemCount={}, totalAmount=${}",
            event.orderId(),
            event.itemCount(),
            event.totalAmount()
        );
    }
}
