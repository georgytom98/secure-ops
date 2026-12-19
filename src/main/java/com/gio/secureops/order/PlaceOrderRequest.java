package com.gio.secureops.order;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

public record PlaceOrderRequest(
    
    @NotEmpty(message = "items must not be empty")
    List<@Valid PlaceOrderItemRequest> items
) {
}