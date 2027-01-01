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
import org.springframework.transaction.annotation.Transactional;

import com.gio.secureops.membership.User;
import com.gio.secureops.membership.UserRepository;


@Service
public class RefreshTokenService {
    
    private final RefreshTokenRepository refreshTokenRepository;
    private final RefreshTokenRevocationService refreshTokenRevocationService;
    private final UserRepository userRepository;
    private final long expiresInSeconds;

    private final SecureRandom secureRandom = new SecureRandom();

    public RefreshTokenService(
        RefreshTokenRepository refreshTokenRepository,
        RefreshTokenRevocationService refreshTokenRevocationService,
        UserRepository userRepository,
        @Value("${app.security.refresh-token.expires-in-seconds}") long expiresInSeconds
    ) {
        this.refreshTokenRepository = refreshTokenRepository;
        this.refreshTokenRevocationService = refreshTokenRevocationService;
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

    @Transactional
    public RotatedRefreshToken rotate(String rawToken) {
        String tokenHash = hashToken(rawToken);

        RefreshToken existing = refreshTokenRepository
            .findByTokenHashForUpdate(tokenHash)
            .orElseThrow(() -> new BadCredentialsException("invalid refresh token"));

        Instant now = Instant.now();
        
        if (existing.isRevoked()) {
            refreshTokenRevocationService.revokeFamily(existing.getFamilyId());

            throw new BadCredentialsException("invalid refresh token");
        }

        if (existing.isExpired(now)) {
            existing.revoke(now);
            throw new BadCredentialsException("Refresh token is expired");
        }

        String newRawToken = generateRawToken();
        String newTokenHash = hashToken(newRawToken);

        existing.revoke(now);
        existing.markReplacedBy(newTokenHash);

        RefreshToken replacement = new RefreshToken(
            existing.getUser(),
            newTokenHash,
            existing.getFamilyId(),
            now.plusSeconds(expiresInSeconds),
            now
        );

        refreshTokenRepository.save(replacement);

        return new RotatedRefreshToken(
            existing.getUser().getEmail(),
            newRawToken,
            expiresInSeconds
        );
    }

    @Transactional
    public Long logout(String rawToken) {
        String tokenHash = hashToken(rawToken);
        Instant now = Instant.now();

        return refreshTokenRepository
            .findByTokenHashForUpdate(tokenHash)
            .map(token -> {
                refreshTokenRepository.
                    findByFamilyIdAndRevokedAtIsNull(token.getFamilyId())
                    .forEach(t -> t.revoke(now));
                return token.getUser().getId();
            })
            .orElse(null);
    }

    @Transactional
    public void oldLogout(String rawToken) {
        String tokenHash = hashToken(rawToken);

        refreshTokenRepository
            .findByTokenHashForUpdate(tokenHash)
            .ifPresent(token -> 
                refreshTokenRevocationService
                    .revokeFamily(token.getFamilyId())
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
            rawToken,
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
                rawToken.getBytes(StandardCharsets.UTF_8)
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
