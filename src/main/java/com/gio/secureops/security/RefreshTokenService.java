package com.gio.secureops.security;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Service;

import com.gio.secureops.membership.User;
import com.gio.secureops.membership.UserNotFoundException;
import com.gio.secureops.membership.UserRepository;
import com.nimbusds.jose.util.StandardCharset;

import jakarta.transaction.Transactional;

@Service
public class RefreshTokenService {
    
    private final RefreshTokenRepository refreshTokenRepository;
    private final UserRepository userRepository;
    private final long expiresInSeconds;

    private final SecureRandom secureRandom = new SecureRandom();

    public RefreshTokenService(
        RefreshTokenRepository refreshTokenRepository,
        UserRepository userRepository,
        @Value("${app.security.refresh-token.expires-in-seconds}") long expiresInSeconds
    ) {
        this.refreshTokenRepository = refreshTokenRepository;
        this.userRepository = userRepository;
        this.expiresInSeconds = expiresInSeconds;
    }

    @Transactional
    public IssuedRefreshToken issue(Long userId) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new BadCredentialsException("Invalid user"));
        
        return createToken(
            user,
            UUID.randomUUID().toString()
        );
    }

    private IssuedRefreshToken createToken(User user, String familyId) {
        
        String rawToken = generateRawToken();
        String tokenHash = hashToken(rawToken);

        Instant now = Instant.now();

        RefreshToken refreshToken = new RefreshToken(
            user,
            tokenHash,
            familyId,
            now.plusSeconds(expiresInSeconds),
            now
        );

        refreshTokenRepository.save(refreshToken);

        return new IssuedRefreshToken(
            user.getEmail(),
            expiresInSeconds
        );
    }

    private String generateRawToken() {
        byte[] randomBytes = new byte[32];

        secureRandom.nextBytes(randomBytes);

        return Base64.getUrlEncoder()
            .withoutPadding()
            .encodeToString(randomBytes);
    }

    private String hashToken(String rawToken) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                rawToken.getBytes(StandardCharset.UTF_8)
            );

            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException(
                "SHA-256 algorithm is unavailable",
                ex
            );
        }
    }
}
