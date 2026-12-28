package com.gio.secureops.order;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@Schema(description = "Single product line inside an order request")
public record PlaceOrderItemRequest(

    @Schema(description = "ID of the product to order", example = "1")
    @NotNull(message = "product id is required")
    @Positive(message = "id must be positive")
    Long productId,

    @Schema(description = "Quantity to order", example = "2")
    @NotNull(message = "quantity is required")
    @Min(1)
    Integer quantity
) {
}