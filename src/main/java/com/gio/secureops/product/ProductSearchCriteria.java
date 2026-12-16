package com.gio.secureops.product;

import java.math.BigDecimal;

public record ProductSearchCriteria(
    BigDecimal minPrice,
    BigDecimal maxPrice,
    Integer minStock,
    Integer maxStock,
    String name
) {
}