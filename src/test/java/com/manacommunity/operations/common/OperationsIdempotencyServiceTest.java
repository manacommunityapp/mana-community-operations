package com.manacommunity.operations.common;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class OperationsIdempotencyServiceTest {

    private OperationsIdempotencyService idempotencyService;

    @BeforeEach
    void setUp() {
        idempotencyService = new OperationsIdempotencyService();
    }

    @Test
    void checkAndRegister_allowsFirstCall() {
        assertDoesNotThrow(() -> idempotencyService.checkAndRegister("key-12345"));
    }

    @Test
    void checkAndRegister_rejectsDuplicateCall() {
        idempotencyService.checkAndRegister("key-duplicate");
        assertThrows(IllegalStateException.class, () -> idempotencyService.checkAndRegister("key-duplicate"));
    }

    @Test
    void checkAndRegister_ignoresNullOrBlank() {
        assertDoesNotThrow(() -> idempotencyService.checkAndRegister(null));
        assertDoesNotThrow(() -> idempotencyService.checkAndRegister("   "));
    }

    @Test
    @SuppressWarnings("unchecked")
    void checkAndRegister_usesRedisSetIfAbsentWhenAvailable() {
        StringRedisTemplate redis = mock(StringRedisTemplate.class);
        ValueOperations<String, String> valueOps = mock(ValueOperations.class);
        when(redis.opsForValue()).thenReturn(valueOps);
        when(valueOps.setIfAbsent(eq("mw:idempotency:req-1"), anyString(), any(Duration.class)))
                .thenReturn(Boolean.TRUE)
                .thenReturn(Boolean.FALSE);

        OperationsIdempotencyService distributed = new OperationsIdempotencyService(redis);
        assertDoesNotThrow(() -> distributed.checkAndRegister("req-1"));
        assertThrows(IllegalStateException.class, () -> distributed.checkAndRegister("req-1"));
    }
}
