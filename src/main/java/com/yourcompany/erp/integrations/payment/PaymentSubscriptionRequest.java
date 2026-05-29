package com.yourcompany.erp.integrations.payment;

import java.math.BigDecimal;
import java.util.UUID;

public record PaymentSubscriptionRequest(
        UUID tenantId,
        String providerCustomerId,
        String planCode,
        BigDecimal amount,
        String currency) {
}
