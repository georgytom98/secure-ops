package com.gio.secureops.security;

import java.time.Instant;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;


@Service
public class RefreshTokenRevocationService {
    
    private final RefreshTokenRepository refreshTokenRepository;

    public RefreshTokenRevocationService(RefreshTokenRepository refreshTokenRepository) {
        this.refreshTokenRepository = refreshTokenRepository;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void revokeFamily(String familyId) {
        Instant now = Instant.now();

        refreshTokenRepository
            .findByFamilyIdAndRevokedAtIsNull(familyId)
            .forEach(token -> token.revoke(now));     
    }
}

