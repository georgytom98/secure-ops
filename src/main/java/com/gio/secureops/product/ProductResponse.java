package com.gio.secureops.product;

import java.math.BigDecimal;
import java.time.Instant;

public record ProductResponse(
    Long id,
    String name,
    BigDecimal price,
    String description,
    int stockQuantity,
    Instant createdAt,
    Instant updatedAt,
    CategoryResponse category
) {
}
