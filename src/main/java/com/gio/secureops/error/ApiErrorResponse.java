package com.gio.secureops.error;

import java.time.Instant;
import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;

public record ApiErrorResponse(

    @Schema(
        description = "Time when the exception occured",
        example = "2038-03-04T03:14:98.887304Z"
    )
    Instant timestamp,

    @Schema(
        description = "HTTP Status code",
        example = "404"
    )
    int status,

    @Schema(
        description = "HTTP reason phrase",
        example = "Bad Request"
    )
    String error,

    @Schema(
        description = "Human-readable error message",
        example = "Validation failed"
    )
    String message,

    @Schema(
        description = "Request path where the error occured",
        example = "/api/products"
    )
    String path,

    @Schema(
        description = "Field-level validation errors, empty when not applicable"
    )
    List<FieldValidationError> fieldErrors
) {
}
