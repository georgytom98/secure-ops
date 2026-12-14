package com.gio.secureops.error;

public record FieldValidationError(
    String field,
    String message
) {
}
