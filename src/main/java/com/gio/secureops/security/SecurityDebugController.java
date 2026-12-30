package com.gio.secureops.security;

import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/me")
public class SecurityDebugController {
    
    @GetMapping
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
