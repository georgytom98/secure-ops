package com.gio.secureops.order;

import java.math.BigDecimal;

public record OrderItemResponse(
    Long id,
    Long productId,
    String productName,
    Integer quantity,
    BigDecimal priceAtPurchase,
    BigDecimal lineTotal
) {
}