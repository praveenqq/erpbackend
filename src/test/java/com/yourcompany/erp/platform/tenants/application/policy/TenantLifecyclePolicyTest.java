package com.yourcompany.erp.platform.tenants.application.policy;

import com.yourcompany.erp.common.exception.BusinessException;
import com.yourcompany.erp.platform.tenants.domain.TenantStatus;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TenantLifecyclePolicyTest {

    private final TenantLifecyclePolicy policy = new TenantLifecyclePolicy();

    @Test
    void allowsValidTransitions() {
        assertDoesNotThrow(() -> policy.assertTransition(TenantStatus.PENDING, TenantStatus.PROVISIONING));
        assertDoesNotThrow(() -> policy.assertTransition(TenantStatus.PROVISIONING, TenantStatus.ACTIVE));
        assertDoesNotThrow(() -> policy.assertTransition(TenantStatus.ACTIVE, TenantStatus.SUSPENDED));
        assertDoesNotThrow(() -> policy.assertTransition(TenantStatus.SUSPENDED, TenantStatus.ACTIVE));
        assertDoesNotThrow(() -> policy.assertTransition(TenantStatus.CANCELLED, TenantStatus.ARCHIVED));
    }

    @Test
    void rejectsInvalidTransitions() {
        assertThrows(BusinessException.class,
                () -> policy.assertTransition(TenantStatus.CANCELLED, TenantStatus.ACTIVE));
        assertThrows(BusinessException.class,
                () -> policy.assertTransition(TenantStatus.PENDING, TenantStatus.ACTIVE));
    }
}
