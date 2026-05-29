package com.yourcompany.erp.integrations.payment;

import java.math.BigDecimal;

public record PaymentWebhookResult(
        String action,
        String providerSubscriptionId,
        String providerCustomerId,
        String providerInvoiceId,
        String providerPaymentId,
        BigDecimal amount,
        String currency,
        String failureReason,
        boolean success) {

    public static PaymentWebhookResult ignored() {
        return new PaymentWebhookResult("IGNORED", null, null, null, null, null, null, null, true);
    }
}
