package com.gio.secureops.product;

import java.math.BigDecimal;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Optional filters for searching products")
public record ProductSearchCriteria(

    @Schema(
        description = "Minimum product price",
        example = "10.00",
        nullable = true
    )
    BigDecimal minPrice,
    
    @Schema(
        description = "Maximum product price",
        example = "100.00",
        nullable = true
    )
    BigDecimal maxPrice,

    @Schema(
        description = "Minimum Stock Quantity",
        nullable = true
    )
    Integer minStock,

    @Schema(
        description = "Maximum Stock Quantity",
        nullable = true
    )
    Integer maxStock,

    @Schema(
        description = "Filter products whose name contains this value",
        example = "mouse",
        nullable = true
    )
    String name
) {
}
