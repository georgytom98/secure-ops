package com.gio.secureops.product;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public record UpdateProductRequest(

    @NotBlank
    String name,

    @Positive
    BigDecimal price
) {
}