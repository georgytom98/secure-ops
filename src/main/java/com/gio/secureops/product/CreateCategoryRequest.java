package com.gio.secureops.product;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateCategoryRequest(

    @NotBlank(message = "name must not be blank")
    @Size(max = 100, message = "name must be within 100 characters")
    String name
) {
}