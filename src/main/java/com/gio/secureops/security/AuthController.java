package com.gio.secureops.security;

import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@Tag(
    name = "Authentication",
    description = "Login endpoint for receiving JWT accessToken"
)
@RestController
@RequestMapping("/api/auth")
public class AuthController {
    
    private final AuthenticationManager authenticationManager;
    private final JwtTokenService jwtTokenService;

    public AuthController(
        AuthenticationManager authenticationManager,
        JwtTokenService jwtTokenService
    ) {
        this.authenticationManager = authenticationManager;
        this.jwtTokenService = jwtTokenService;
    }

    @Operation(
        summary = "Login",
        description = "Authenticates a user with email and password and returns a JWT access token."
    )
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
        @Valid @RequestBody LoginRequest request
    ) {
        Authentication authenticationRequest =
            UsernamePasswordAuthenticationToken.unauthenticated(
                request.email(), request.password());

        Authentication authenticationResult =
                authenticationManager.authenticate(authenticationRequest);

        JwtToken jwtToken = jwtTokenService.generateToken(authenticationResult);

        return ResponseEntity.ok(new LoginResponse(
            jwtToken.tokenValue(),
            "Bearer",
            jwtToken.expiresInSeconds()
        ));
    }  
}
