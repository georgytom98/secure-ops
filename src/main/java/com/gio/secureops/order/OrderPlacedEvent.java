package com.gio.secureops.order;

import java.math.BigDecimal;
import java.time.Instant;

public record OrderPlacedEvent(
    Long orderId,
    int itemCount,
    BigDecimal totalAmount,
    Instant occurredAt
) {
}
