package com.gio.secureops.security;

public record IssuedRefreshToken(
    String tokenValue,
    long expiresInSeconds
) {
}
