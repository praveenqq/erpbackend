package com.yourcompany.erp.tenancy;

import com.yourcompany.erp.common.exception.BusinessException;
import com.yourcompany.erp.tenancy.context.TenantContext;
import com.yourcompany.erp.tenancy.context.TenantContextHolder;
import com.yourcompany.erp.tenancy.guard.TenantAccessGuard;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TenantAccessGuardTest {

    private final TenantAccessGuard guard = new TenantAccessGuard();

    @AfterEach
    void tearDown() {
        TenantContextHolder.clear();
    }

    @Test
    void requireTenantId_returnsContextTenant() {
        UUID tenantId = UUID.randomUUID();
        TenantContextHolder.set(TenantContext.of(tenantId));
        assertEquals(tenantId, guard.requireTenantId());
    }

    @Test
    void requireTenantId_throwsWhenMissing() {
        assertThrows(BusinessException.class, guard::requireTenantId);
    }

    @Test
    void assertSameTenant_throwsOnMismatch() {
        UUID current = UUID.randomUUID();
        UUID other = UUID.randomUUID();
        TenantContextHolder.set(TenantContext.of(current));
        assertThrows(BusinessException.class, () -> guard.assertSameTenant(other));
    }
}
