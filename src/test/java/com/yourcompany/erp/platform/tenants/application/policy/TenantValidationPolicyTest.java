package com.yourcompany.erp.platform.tenants.application.policy;

import com.yourcompany.erp.common.exception.BusinessException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TenantValidationPolicyTest {

    private final TenantValidationPolicy policy = new TenantValidationPolicy();

    @Test
    void validatesCurrencyAndTimezone() {
        assertDoesNotThrow(() -> policy.validateCurrency("USD"));
        assertDoesNotThrow(() -> policy.validateTimezone("UTC"));
        assertThrows(BusinessException.class, () -> policy.validateCurrency("INVALID"));
        assertThrows(BusinessException.class, () -> policy.validateTimezone("Not/A/Zone"));
    }
}
