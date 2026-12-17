package com.gio.secureops.product;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record PatchProductRequest(
    
    @Pattern(regexp = ".*\\S.*", message = "name must not be blank")
    @Size(max = 100, message = "name must be within 100 characters")
    String name,

    @DecimalMin("0.01")
    @Positive(message = "price must be positive")
    BigDecimal price,

    @PositiveOrZero(message = "stock quantity must be zero or more")
    @Min(0)
    Integer stockQuantity,

    @Positive(message = "category Id must be positive")
    Long categoryId
) {
}
