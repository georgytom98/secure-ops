package com.gio.secureops.error;

import java.util.List;

public record ApiErrorResponse(
    int status,
    String message,
    List<FieldValidationError> fieldErrors
) {
}
