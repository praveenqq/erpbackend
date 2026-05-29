package com.yourcompany.erp.platform.tenants.application.policy;

import com.yourcompany.erp.common.exception.BusinessException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TenantSlugPolicyTest {

    private final TenantSlugPolicy policy = new TenantSlugPolicy();

    @Test
    void normalizesSlug() {
        assertEquals("my-company", policy.normalize("My-Company"));
    }

    @Test
    void rejectsReservedSlug() {
        assertThrows(BusinessException.class, () -> policy.validate("admin"));
    }

    @Test
    void derivesCode() {
        assertEquals("MY_COMPANY", policy.deriveCode("my-company"));
    }
}
