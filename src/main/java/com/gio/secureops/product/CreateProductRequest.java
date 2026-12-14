package com.gio.secureops.product;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public record CreateProductRequest(
    
    @NotBlank(message = "name must not be blank")
    String name,

    @Positive(message = "price must be positive")
    BigDecimal price
) { 
}
