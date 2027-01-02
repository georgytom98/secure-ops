package com.gio.secureops.security;

import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

@Component
public class CurrentUserProvider {
    
    public Long requireUserId() {
        JwtAuthenticationToken authentication =
            requiresJwtAuthentication();

        String subject = authentication.getToken().getSubject();

        if (subject == null || subject.isBlank()) {
            throw new AuthenticationCredentialsNotFoundException(
                "Authentication token has no subject"
            );
        }

        try {
            return Long.valueOf(subject);
        } catch (NumberFormatException ex) {
            throw new AuthenticationCredentialsNotFoundException(
                "Authentication token has invalid subject",
                ex
            );
        }
    }

    public String requireEmail() {
        JwtAuthenticationToken authentication =
            requiresJwtAuthentication();

        String email = authentication
            .getToken()
            .getClaimAsString("email");

        if (email == null || email.isBlank()) {
            throw new AuthenticationCredentialsNotFoundException(
                "Authentication token has no email"
            );
        }

        if (!email.matches("^(?!\\.)[^@\\s]+@[^@\\s]+\\.[^@\\s]{2,}$")) {
            throw new AuthenticationCredentialsNotFoundException(
                "Authentication email is invalid");
        }

        return email;
    }

    private JwtAuthenticationToken requiresJwtAuthentication() {
        Authentication authentication = SecurityContextHolder
            .getContext()
            .getAuthentication();

        if (!(authentication instanceof JwtAuthenticationToken jwtAuthentication)) {
            throw new AuthenticationCredentialsNotFoundException(
                "JWT authentication is required");
        }

        return jwtAuthentication;
    }
}
