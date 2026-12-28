package com.gio.secureops.product;

import java.math.BigDecimal;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

@Schema(description = "Request body for fully updating a product")
public record UpdateProductRequest(

    @Schema(
        description = "Update product name",
        example = "Liquitex Professional Heavy Body Pyrole Red Acrylic"
    )
    @NotBlank(message = "name must not be blank")
    @Size(max = 100, message = "name must be atmost 100 characters")
    String name,

    @Schema(
        description = "Update product price",
        example = "12.99"
    )
    @DecimalMin("0.01")
    @Positive(message = "price must be positive")
    @NotNull(message = "price is required")
    BigDecimal price,

    @Schema(
        description = "Update available stock quantity",
        example = "13"
    )
    @NotNull(message = "stock quantity is required")
    @PositiveOrZero(message = "stock quantity must be zero or more")
    Integer stockQuantity,

    @Schema(
        description = "Update category Id",
        example = "2"
    )
    @NotNull(message = "category Id is required")
    @Positive(message = "category Id must be positive")
    Long categoryId
) {
}