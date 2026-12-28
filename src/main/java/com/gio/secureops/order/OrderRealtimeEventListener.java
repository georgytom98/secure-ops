package com.gio.secureops.order;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import com.gio.secureops.realtime.OrderRealtimeMessage;
import com.gio.secureops.realtime.OrderWebSocketHandler;

@Component
public class OrderRealtimeEventListener {
    
    private static final Logger log =
        LoggerFactory.getLogger(OrderRealtimeEventListener.class);
    
    private final OrderWebSocketHandler orderWebSocketHandler;

    public OrderRealtimeEventListener(OrderWebSocketHandler orderWebsocketHandler) {
        this.orderWebSocketHandler = orderWebsocketHandler;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleOrderPlaced(OrderPlacedEvent event) {
        OrderRealtimeMessage message = new OrderRealtimeMessage(
            "ORDER_PLACED",
            event.orderId(),
            event.itemCount(),
            event.totalAmount(),
            event.occurredAt()
        );

        orderWebSocketHandler.broadcast(message);

        log.info("OrderPlacedEvent broadcast to WebSocket client: orderId={}",
            event.orderId()
        );
    }
}
