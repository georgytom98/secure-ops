package com.gio.secureops.realtime;

import java.math.BigDecimal;
import java.time.Instant;

public record OrderRealtimeMessage(
    String type,
    Long orderId,
    int itemCount,
    BigDecimal totalAmount,
    Instant occuredAt
) {
}