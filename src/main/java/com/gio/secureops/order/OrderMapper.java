package com.gio.secureops.order;

import org.springframework.stereotype.Component;

@Component
public class OrderMapper {
    
    public OrderResponse toOrderResponse(Order order) {        
        return new OrderResponse(
            order.getId(),
            order.getStatus(),
            order.getTotalAmount(),
            order.getCreatedAt(),
            order.getItems()
                .stream()
                .map(this::toItemResponse)
                .toList()
        );
    }

    private OrderItemResponse toItemResponse(OrderItem orderItem) {
        return new OrderItemResponse(
            orderItem.getId(),
            orderItem.getProduct().getId(),
            orderItem.getProduct().getName(),
            orderItem.getQuantity(),
            orderItem.getPriceAtPurchase(),
            orderItem.getLineTotal()
        );
    }
}
