package com.gio.secureops.security;

public record JwtToken(
    String tokenValue,
    long expiresInSeconds
) {
}
