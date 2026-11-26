package com.manacommunity.operations.common;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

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
}
