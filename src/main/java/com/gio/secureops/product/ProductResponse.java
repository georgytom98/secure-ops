package com.gio.secureops.product;

import java.math.BigDecimal;

public record ProductResponse(
    String name,
    BigDecimal price
) {
}
