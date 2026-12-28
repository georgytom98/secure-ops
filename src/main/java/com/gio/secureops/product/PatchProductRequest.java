package com.gio.secureops.product;

import java.math.BigDecimal;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

@Schema(description = "Request body for partially updating a product. Only provided fields are changed.")
public record PatchProductRequest(
    
    @Schema(
        description = "New product name. Leave absent to keep the current name.",
        example = "Wireless Mouse Pro",
        nullable = true
    )
    @Pattern(regexp = ".*\\S.*", message = "name must not be blank")
    @Size(max = 100, message = "name must be within 100 characters")
    String name,


    @Schema(
        description = "New product price. Leave absent to keep the current price.",
        example = "34.99",
        nullable = true
    )
    @DecimalMin("0.01")
    @Positive(message = "price must be positive")
    BigDecimal price,

    @Schema(
        description = "New stock quantity. Leave absent to keep the current stock quantity.",
        example = "15",
        nullable = true
    )
    @PositiveOrZero(message = "stock quantity must be zero or more")
    @Min(0)
    Integer stockQuantity,

    @Schema(
        description = "New category ID. Leave absent to keep the current category.",
        example = "2",
        nullable = true
    )
    @Positive(message = "category Id must be positive")
    Long categoryId
) {
}
