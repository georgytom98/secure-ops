package com.gio.secureops.security;

import java.time.Instant;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;


@Service
public class JwtTokenService {

    private final JwtEncoder jwtEncoder;
    private final long expiresInSeconds;
    private final String issuer;

    public JwtTokenService(
        JwtEncoder jwtEncoder,
        @Value("${app.security.jwt.expires-in-seconds}") long expiresInSeconds,
        @Value("${app.security.jwt.issuer}") String issuer
    ) {
        this.jwtEncoder = jwtEncoder;
        this.expiresInSeconds = expiresInSeconds;
        this.issuer = issuer;
    }

    public JwtToken generateToken(Authentication authentication) {
        Instant now = Instant.now();
        Instant expiresAt = now.plusSeconds(expiresInSeconds);

        JwtClaimsSet claims = JwtClaimsSet.builder()
            .issuer(issuer)
            .subject(resolveSubject(authentication))
            .issuedAt(now)
            .expiresAt(expiresAt)
            .claim("email", resolveEmail(authentication))
            .claim("roles", resolveRoles(authentication))
            .build();

        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();

        JwtEncoderParameters parameters = JwtEncoderParameters.from(
            header, claims
        );

        String jwtToken = jwtEncoder.encode(parameters).getTokenValue();

        return new JwtToken(jwtToken, expiresInSeconds);
    }

    private String resolveSubject(Authentication authentication) {
        Object principlal = authentication.getPrincipal();

        if (principlal instanceof SecurityUserPrincipal securityUser) {
            return securityUser.getId().toString();
        }

        return authentication.getName();
    }

    private String resolveEmail(Authentication authentication) {
        Object principlal = authentication.getPrincipal();

        if (principlal instanceof SecurityUserPrincipal securityUser) {
            return securityUser.getEmail();
        }

        return authentication.getName();
    }

    private List<String> resolveRoles(Authentication authentication) {
        return authentication.getAuthorities()
            .stream()
            .map(GrantedAuthority::getAuthority)
            .filter(authority -> authority.startsWith("ROLE_"))
            .toList();
    }
}
