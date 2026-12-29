package com.gio.secureops.product;

import java.math.BigDecimal;
import java.time.Instant;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Product response returned by the API")
public record ProductResponse(

    @Schema(example = "1")
    Long id,

    @Schema(example = "Artists Loft Brush Set")
    String name,

    @Schema(example = "29.99")
    BigDecimal price,

    @Schema(example = "12 pc Mixed Media Brush Set")
    String description,

    @Schema(example = "20")
    Integer stockQuantity,

    @Schema(example = "2026-08-28T22:54:00Z")
    Instant createdAt,

    @Schema(example = "2026-08-28T22:59:00Z")
    Instant updatedAt,

    @Schema(description = "Category assigned to this product")
    CategoryResponse category
) {
}