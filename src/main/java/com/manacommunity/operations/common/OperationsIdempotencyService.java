package com.manacommunity.operations.common;

import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-process idempotency guard for operational requests.
 */
@Service
public class OperationsIdempotencyService {

    private static final long TTL_SECONDS = 86_400; // 24 hours

    private final ConcurrentHashMap<String, Instant> seen = new ConcurrentHashMap<>();

    public void checkAndRegister(String key) {
        if (key == null || key.isBlank()) {
            return;
        }
        evictExpired();
        Instant existing = seen.putIfAbsent(key, Instant.now());
        if (existing != null) {
            throw new IllegalStateException("Duplicate request: idempotency key already used.");
        }
    }

    private void evictExpired() {
        Instant cutoff = Instant.now().minusSeconds(TTL_SECONDS);
        seen.entrySet().removeIf(e -> e.getValue().isBefore(cutoff));
    }
}
