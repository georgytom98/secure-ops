package com.gio.secureops.order;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record PlaceOrderItemRequest(

    @NotNull(message = "product id is required")
    @Positive(message = "id must be positive")
    Long productId,

    @NotNull(message = "quantity is required")
    @Min(1)
    Integer quantity
) {
}