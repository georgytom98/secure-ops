package com.gio.secureops.security;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Response returned after successful login")
public record LoginResponse(

    @Schema(description = "JWT access token")
    String accessToken,

    @Schema(
        description = "Token type to use in the Authorization header",
        example = "Bearer"
    )
    String tokenType,

    @Schema(
        description = "Access token lifetime in seconds",
        example = "3600"
    )
    long expiresInSeconds
) {
}