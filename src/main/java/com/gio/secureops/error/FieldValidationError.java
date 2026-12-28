package com.gio.secureops.error;

import io.swagger.v3.oas.annotations.media.Schema;

public record FieldValidationError(
    @Schema(
        description = "Name of the invalid field",
        example = "name"
    )
    String field,

    @Schema(
        description = "Validation message for the field",
        example = "name must not be blank"
    )
    String message
) {
}
