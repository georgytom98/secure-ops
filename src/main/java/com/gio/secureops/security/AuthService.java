package com.gio.secureops.security;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
public class AuthService {
    
    private static final Logger log =
        LoggerFactory.getLogger(AuthService.class);

    private final AuthenticationManager authenticationManager;
    private final JwtTokenService jwtTokenService;
    private final RefreshTokenService refreshTokenService;
    private final SecurityUserDetailsService userDetailsService;

    public AuthService(
        AuthenticationManager authenticationManager,
        JwtTokenService jwtTokenService,
        RefreshTokenService refreshTokenService,
        SecurityUserDetailsService userDetailsService
    ) {
        this.authenticationManager = authenticationManager;
        this.jwtTokenService = jwtTokenService;
        this.refreshTokenService = refreshTokenService;
        this.userDetailsService = userDetailsService;
    }

    @Transactional
    public LoginResponse login(LoginRequest request) {

        Authentication unauthenticated =
            UsernamePasswordAuthenticationToken.unauthenticated(
                request.email(),
                request.password());
        
        Authentication authentication =
            authenticationManager.authenticate(unauthenticated);

        JwtToken accessToken = jwtTokenService.generateToken(authentication);

        SecurityUserPrincipal principal =
            (SecurityUserPrincipal) authentication.getPrincipal();

        IssuedRefreshToken refreshToken =
            refreshTokenService.issue(principal.getId());

        log.info("Access tokens created: userId={}, email={}",
            principal.getId(),
            principal.getEmail()
        );

        return buildResponse(
            accessToken,
            refreshToken.tokenValue(),
            refreshToken.expiresInSeconds()
        );
    }

    @Transactional
    public LoginResponse refresh(RefreshTokenRequest request) {
        RotatedRefreshToken rotated =
            refreshTokenService.rotate(request.refreshToken());
        
        UserDetails userDetails = userDetailsService
            .loadUserByUsername(rotated.userEmail());
        
        Authentication authentication =
            UsernamePasswordAuthenticationToken
            .authenticated(
                userDetails,
                null,
                userDetails.getAuthorities()
            );
        
        JwtToken jwtToken = jwtTokenService.generateToken(authentication);
        
        SecurityUserPrincipal principal =
            (SecurityUserPrincipal) authentication.getPrincipal();

        log.info("Token rotation completed: userId={}, email={}",
            principal.getId(),
            principal.getEmail()
        );

        return buildResponse(
            jwtToken,
            rotated.tokenValue(),
            rotated.expiresInSeconds()
        );
    }

    @Transactional
    public void logout(RefreshTokenRequest request) {
        Long loggedOutUserId =
            refreshTokenService.logout(request.refreshToken());
        if (loggedOutUserId != null)
            log.info("User logged out: userId={}", loggedOutUserId);
    }

    private LoginResponse buildResponse(
        JwtToken accessToken,
        String refreshToken,
        long refreshExpiresInSeconds
    ) {
        return new LoginResponse(
            accessToken.tokenValue(),
            refreshToken,
            "Bearer",
            accessToken.expiresInSeconds(),
            refreshExpiresInSeconds
        );
    }
}
