package com.gio.secureops.order;

import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

@Schema(description = "Request body for placing a new order")
public record PlaceOrderRequest(

    @Schema(
        description = "Items to include in the order"
    )
    @NotEmpty
    List<@Valid PlaceOrderItemRequest> items
) {
}