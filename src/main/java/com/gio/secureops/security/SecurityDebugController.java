package com.gio.secureops.security;

import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import com.gio.secureops.config.OpenApiConfig;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;

@SecurityRequirement(name = OpenApiConfig.BEARER_AUTH_SCHEME)
@RestController
public class SecurityDebugController {
    
    @GetMapping("/api/me")
    public CurrentUserResponse me(Authentication authentication) {
        List<String> authorities = authentication.getAuthorities()
            .stream()
            .map(authority -> authority.getAuthority())
            .toList();

        return new CurrentUserResponse(
            authentication.getName(),
            authorities
        );
    }
}
