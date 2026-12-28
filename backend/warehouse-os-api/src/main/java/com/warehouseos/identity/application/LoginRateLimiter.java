package com.warehouseos.identity.application;

import com.warehouseos.shared.api.WosErrorCode;
import com.warehouseos.shared.api.WosException;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Service;

/**
 * Thread-safe sliding-window login rate limiter (GATE-02-04).
 * SECURITY NOTE: Single-node in-memory implementation; replace with Redis-backed bucket for multi-instance prod.
 */
@Service
public class LoginRateLimiter {

    private static final int MAX_ATTEMPTS = 5;
    private static final long WINDOW_SECONDS = 60;

    private record Bucket(int count, long windowStartEpochSec) {}

    private final Map<String, Bucket> buckets = new ConcurrentHashMap<>();

    public void checkAllowed(String key) {
        long now = Instant.now().getEpochSecond();
        Bucket updated = buckets.compute(key.toLowerCase(), (k, existing) -> {
            if (existing == null || now - existing.windowStartEpochSec() >= WINDOW_SECONDS) {
                return new Bucket(1, now);
            }
            return new Bucket(existing.count() + 1, existing.windowStartEpochSec());
        });
        if (updated.count() > MAX_ATTEMPTS) {
            throw new WosException(
                    WosErrorCode.TOO_MANY_REQUESTS,
                    "Too many login attempts. Please wait before trying again.");
        }
    }

    public void reset(String key) {
        buckets.remove(key.toLowerCase());
    }
}
