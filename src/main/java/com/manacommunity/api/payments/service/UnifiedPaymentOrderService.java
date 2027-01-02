package com.manacommunity.api.payments.service;

import org.springframework.stereotype.Service;
import java.math.BigDecimal;

@Service("legacyOpsUnifiedPaymentOrderService")
public class UnifiedPaymentOrderService {
    public void initiateRefund(Long orderId, BigDecimal amount) {
        // Stub: actual refund coordinated via payment-service
    }
}
