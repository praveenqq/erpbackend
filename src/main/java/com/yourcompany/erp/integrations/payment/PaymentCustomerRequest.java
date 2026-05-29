package com.yourcompany.erp.integrations.payment;

import java.util.UUID;

public record PaymentCustomerRequest(UUID tenantId, String email, String name) {
}
