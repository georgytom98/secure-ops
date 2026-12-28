package com.gio.secureops.product;

import java.math.BigDecimal;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Schema(description = "Request body for creating a product")
public record CreateProductRequest(

    @Schema(
        description = "Product name",
        example = "Liquitex Heavy Body Ultramarine Blue Acrylic"
    )
    @NotBlank
    @Size(max = 100)
    String name,

    @Schema(
        description = "Product price",
        example = "29.99"
    )
    @NotNull
    @DecimalMin("0.01")
    BigDecimal price,

    @Schema(
        description = "Available stock quantity",
        example = "20"
    )
    @NotNull
    @Min(0)
    Integer stockQuantity,

    @Schema(
        description = "ID of the category this product belongs to",
        example = "2"
    )
    @NotNull
    Long categoryId
) {
}