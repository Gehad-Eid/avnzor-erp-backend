package com.avenzur.erp.iam.application;

import com.avenzur.erp.iam.domain.model.RefreshToken;
import com.avenzur.erp.iam.domain.repository.RefreshTokenRepository;
import com.avenzur.erp.iam.infrastructure.security.JwtProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.HexFormat;
import java.util.UUID;

@Service
public class RefreshTokenService {

    private static final Logger log = LoggerFactory.getLogger(RefreshTokenService.class);

    private final RefreshTokenRepository refreshTokenRepository;
    private final JwtProvider jwtProvider;

    public RefreshTokenService(RefreshTokenRepository refreshTokenRepository, JwtProvider jwtProvider) {
        this.refreshTokenRepository = refreshTokenRepository;
        this.jwtProvider = jwtProvider;
    }

    /**
     * Creates a new refresh token for a user, starting a new token family (login).
     */
    @Transactional
    public TokenPair createForLogin(UUID userId) {
        UUID familyId = UUID.randomUUID();
        return createToken(userId, familyId);
    }

    /**
     * Rotates a refresh token: validates the old token, revokes it, and issues a new one.
     * If the old token is already revoked, the entire family is revoked (theft detection).
     */
    @Transactional
    public TokenPair rotate(String rawToken) {
        String hash = hashToken(rawToken);
        RefreshToken existing = refreshTokenRepository.findByTokenHash(hash)
                .orElseThrow(() -> new IllegalArgumentException("Invalid refresh token"));

        if (existing.isRevoked()) {
            log.warn("Reuse of revoked refresh token detected. Revoking family {}.", existing.getFamilyId());
            refreshTokenRepository.revokeFamily(existing.getFamilyId());
            throw new IllegalStateException("Refresh token reuse detected. All sessions revoked.");
        }

        if (existing.isExpired()) {
            existing.revoke();
            refreshTokenRepository.save(existing);
            throw new IllegalArgumentException("Refresh token expired");
        }

        existing.revoke();
        refreshTokenRepository.save(existing);

        return createToken(existing.getUserId(), existing.getFamilyId());
    }

    @Transactional
    public void revokeAllForUser(UUID userId) {
        refreshTokenRepository.revokeAllForUser(userId);
    }

    @Transactional
    public int cleanupExpired() {
        return refreshTokenRepository.deleteExpired();
    }

    private TokenPair createToken(UUID userId, UUID familyId) {
        String rawToken = jwtProvider.generateRefreshTokenValue();
        String hash = hashToken(rawToken);

        Instant expiresAt = Instant.now().plusMillis(jwtProvider.getRefreshTokenExpirationMs());
        var entity = new RefreshToken(userId, hash, expiresAt, familyId);
        refreshTokenRepository.save(entity);

        return new TokenPair(rawToken, expiresAt, userId);
    }

    private String hashToken(String rawToken) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(rawToken.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 not available", e);
        }
    }

    public record TokenPair(String rawToken, Instant expiresAt, UUID userId) {}
}
