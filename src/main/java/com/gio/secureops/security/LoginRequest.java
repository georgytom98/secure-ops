package com.gio.secureops.security;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Request body for logging in and receiving a JWT access token")
public record LoginRequest(

    @Schema(
        description = "User email address",
        example = "dev.user@example.com"
    )
    @NotBlank
    @Email
    String email,

    @Schema(
        description = "User password",
        example = "userpass987"
    )
    @NotBlank
    String password
) {
}