package com.gio.secureops.security;

import java.util.List;

public record CurrentUserResponse(
    String username,
    List<String> authorities
) {
}