package com.gio.secureops.product;

import java.math.BigDecimal;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

public record PatchProductRequest(
    
    @Pattern(regexp = ".*\\S.*", message = "name must not be blank")
    String name,

    @Positive(message = "price must be positive")
    BigDecimal price
) {
}
