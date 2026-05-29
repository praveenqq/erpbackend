package com.yourcompany.erp.platform.tenants.infrastructure.cache;

import com.yourcompany.erp.platform.tenants.domain.Tenant;
import com.yourcompany.erp.platform.tenants.domain.TenantType;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class TenantLookupCacheTest {

    @Test
    void putInvalidateAndLookup() {
        TenantLookupCache cache = new TenantLookupCache();
        Tenant tenant = Tenant.createNew(UUID.randomUUID(), "Legal", "Display", "acme", "ACME",
                TenantType.STANDARD, null);
        cache.put(tenant);
        assertTrue(cache.getBySlug("acme").isPresent());
        cache.invalidate(tenant);
        assertTrue(cache.getBySlug("acme").isEmpty());
    }
}
