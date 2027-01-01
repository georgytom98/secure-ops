package com.gio.secureops.security;

public record RotatedRefreshToken(
    String userEmail,
    String tokenValue,
    long expiresInSeconds
) {
}
