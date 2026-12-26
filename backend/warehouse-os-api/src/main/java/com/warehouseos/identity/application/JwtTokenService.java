package com.warehouseos.identity.application;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.warehouseos.shared.api.WosErrorCode;
import com.warehouseos.shared.api.WosException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Compact HS256 JWT issuer and verifier using Java 21 stdlib (WOS-IAM-002).
 * SECURITY NOTE: Flagged for human security review. Production MUST inject JWT_SECRET (>=32 bytes) via env/vault.
 */
@Service
public class JwtTokenService {

    private static final String ALG = "HmacSHA256";
    private static final Base64.Encoder B64_ENC = Base64.getUrlEncoder().withoutPadding();
    private static final Base64.Decoder B64_DEC = Base64.getUrlDecoder();
    private static final ObjectMapper MAPPER = new ObjectMapper();

    private final byte[] secret;
    private final long accessTtlSeconds;

    public JwtTokenService(
            @Value("${warehouseos.security.jwt-secret:dev-only-insecure-secret-change-in-prod-32bytes-min}") String secret,
            @Value("${warehouseos.security.access-ttl-seconds:900}") long accessTtlSeconds) {
        if (secret == null || secret.getBytes(StandardCharsets.UTF_8).length < 32) {
            throw new IllegalArgumentException("JWT secret must be at least 32 bytes.");
        }
        this.secret = secret.getBytes(StandardCharsets.UTF_8);
        this.accessTtlSeconds = accessTtlSeconds;
    }

    public record TokenClaims(UUID userId, UUID tenantId, String email, Set<String> permissions, long exp) {}

    public String issueAccessToken(UUID userId, UUID tenantId, String email, Set<String> permissions) {
        try {
            long now = Instant.now().getEpochSecond();
            long exp = now + accessTtlSeconds;
            String header = B64_ENC.encodeToString("{\"alg\":\"HS256\",\"typ\":\"JWT\"}".getBytes(StandardCharsets.UTF_8));
            Map<String, Object> payloadMap = Map.of(
                    "sub", userId.toString(),
                    "tid", tenantId.toString(),
                    "email", email,
                    "perms", permissions == null ? Set.of() : permissions,
                    "iat", now,
                    "exp", exp
            );
            String payload = B64_ENC.encodeToString(MAPPER.writeValueAsBytes(payloadMap));
            String signingInput = header + "." + payload;
            String sig = B64_ENC.encodeToString(hmac(signingInput));
            return signingInput + "." + sig;
        } catch (Exception e) {
            throw new IllegalStateException("Failed to issue access token", e);
        }
    }

    public TokenClaims verify(String token) {
        if (token == null || token.isBlank()) {
            throw new WosException(WosErrorCode.UNAUTHORIZED, "Missing access token.");
        }
        String[] parts = token.split("\\.");
        if (parts.length != 3) {
            throw new WosException(WosErrorCode.UNAUTHORIZED, "Malformed access token.");
        }
        byte[] expectedSig = hmac(parts[0] + "." + parts[1]);
        byte[] actualSig;
        try {
            actualSig = B64_DEC.decode(parts[2]);
        } catch (IllegalArgumentException e) {
            throw new WosException(WosErrorCode.UNAUTHORIZED, "Malformed token signature.");
        }
        if (!MessageDigest.isEqual(expectedSig, actualSig)) {
            throw new WosException(WosErrorCode.UNAUTHORIZED, "Invalid token signature.");
        }
        try {
            Map<String, Object> map = MAPPER.readValue(B64_DEC.decode(parts[1]), new TypeReference<>() {});
            long exp = ((Number) map.get("exp")).longValue();
            if (Instant.now().getEpochSecond() >= exp) {
                throw new WosException(WosErrorCode.UNAUTHORIZED, "Access token expired.");
            }
            @SuppressWarnings("unchecked")
            var permsList = (java.util.List<String>) map.getOrDefault("perms", java.util.List.of());
            return new TokenClaims(
                    UUID.fromString((String) map.get("sub")),
                    UUID.fromString((String) map.get("tid")),
                    (String) map.get("email"),
                    Set.copyOf(permsList),
                    exp
            );
        } catch (WosException e) {
            throw e;
        } catch (Exception e) {
            throw new WosException(WosErrorCode.UNAUTHORIZED, "Invalid token claims.");
        }
    }

    public long getAccessTtlSeconds() {
        return accessTtlSeconds;
    }

    private byte[] hmac(String input) {
        try {
            Mac mac = Mac.getInstance(ALG);
            mac.init(new SecretKeySpec(secret, ALG));
            return mac.doFinal(input.getBytes(StandardCharsets.UTF_8));
        } catch (Exception e) {
            throw new IllegalStateException("HMAC computation failed", e);
        }
    }
}
