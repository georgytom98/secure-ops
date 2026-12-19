package com.gio.secureops.product;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.PositiveOrZero;

public record CreateProductRequest(
    
    @NotBlank(message = "name must not be blank")
    @Size(max = 100, message = "name must be within 100 characters")
    String name,

    @DecimalMin(value = "0.01", message = "price must be positive")
    @NotNull(message = "price is required")
    BigDecimal price,

    @NotNull
    @PositiveOrZero(message = "stock quantity is required")
    Integer stockQuantity,

    @NotNull(message = "category id is required")
    @Positive(message = "category id must be postitive")
    Long categoryId
) { 
}
