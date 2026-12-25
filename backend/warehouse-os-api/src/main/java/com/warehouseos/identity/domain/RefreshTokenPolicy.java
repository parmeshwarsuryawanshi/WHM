package com.warehouseos.identity.domain;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.UUID;

/**
 * Opaque single-use refresh token rotation policy (WOS-IAM-005).
 * Only SHA-256 token hashes should ever be persisted — never raw tokens.
 */
public final class RefreshTokenPolicy {

    private static final SecureRandom RANDOM = new SecureRandom();
    private static final Base64.Encoder ENC = Base64.getUrlEncoder().withoutPadding();

    public record IssuedRefreshToken(String rawToken, String tokenHash, Instant expiresAt) {}

    public static IssuedRefreshToken issue(Duration ttl, PasswordHasher hasher) {
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        String raw = UUID.randomUUID() + "." + ENC.encodeToString(bytes);
        return new IssuedRefreshToken(raw, hasher.sha256Hex(raw), Instant.now().plus(ttl));
    }

    public static boolean isExpired(Instant expiresAt, Instant now) {
        return !now.isBefore(expiresAt);
    }

    private RefreshTokenPolicy() {}
}
