package com.gio.secureops.product;

import java.math.BigDecimal;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record PatchProductRequest(
    
    @Pattern(regexp = ".*\\S.*", message = "name must not be blank")
    @Size(max = 100, message = "name must be within 100 characters")
    String name,

    @Positive(message = "price must be positive")
    BigDecimal price
) {
}
