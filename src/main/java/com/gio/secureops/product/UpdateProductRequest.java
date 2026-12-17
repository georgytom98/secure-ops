package com.gio.secureops.product;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record UpdateProductRequest(

    @NotBlank(message = "name must not be blank")
    @Size(max = 100, message = "name must be atmost 100 characters")
    String name,

    @DecimalMin("0.01")
    @Positive(message = "price must be positive")
    @NotNull(message = "price is required")
    BigDecimal price,

    @NotNull(message = "stock quantity is required")
    @PositiveOrZero(message = "stock quantity must be zero or more")
    Integer stockQuantity,

    @NotNull(message = "category Id is required")
    @Positive(message = "category Id must be positive")
    Long categoryId
) {
}