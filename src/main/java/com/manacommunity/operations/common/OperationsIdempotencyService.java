package com.manacommunity.operations.common;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Distributed idempotency guard backed by Redis when available, with an in-memory fallback.
 */
@Service
public class OperationsIdempotencyService {

    private static final long TTL_SECONDS = 86_400; // 24 hours
    private static final String KEY_PREFIX = "mw:idempotency:";

    private final StringRedisTemplate redisTemplate;
    private final ConcurrentHashMap<String, Instant> seen = new ConcurrentHashMap<>();

    public OperationsIdempotencyService() {
        this.redisTemplate = null;
    }

    @Autowired
    public OperationsIdempotencyService(@Autowired(required = false) StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public void checkAndRegister(String key) {
        if (key == null || key.isBlank()) {
            return;
        }
        String normalizedKey = key.trim();
        if (redisTemplate != null) {
            Boolean acquired = redisTemplate.opsForValue().setIfAbsent(
                    KEY_PREFIX + normalizedKey,
                    Instant.now().toString(),
                    Duration.ofSeconds(TTL_SECONDS)
            );
            if (Boolean.FALSE.equals(acquired)) {
                throw new IllegalStateException("Duplicate request: idempotency key already used.");
            }
            return;
        }
        evictExpired();
        Instant existing = seen.putIfAbsent(normalizedKey, Instant.now());
        if (existing != null) {
            throw new IllegalStateException("Duplicate request: idempotency key already used.");
        }
    }

    private void evictExpired() {
        Instant cutoff = Instant.now().minusSeconds(TTL_SECONDS);
        seen.entrySet().removeIf(e -> e.getValue().isBefore(cutoff));
    }
}
