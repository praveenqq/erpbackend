package com.yourcompany.erp.platform.moduleaccess;

import com.yourcompany.erp.platform.moduleaccess.application.EntitlementCacheService;
import com.yourcompany.erp.platform.moduleaccess.infrastructure.persistence.TenantModuleEntitlementJpaEntity;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;

class EntitlementCacheInvalidationTest {

    @Test
    void reloadsAfterInvalidation() {
        EntitlementCacheService cache = new EntitlementCacheService();
        UUID tenantId = UUID.randomUUID();
        AtomicInteger loads = new AtomicInteger();
        List<TenantModuleEntitlementJpaEntity> loaded = cache.getEntitlements(tenantId, () -> {
            loads.incrementAndGet();
            return List.of();
        });
        assertEquals(0, loaded.size());
        assertEquals(1, loads.get());

        cache.getEntitlements(tenantId, () -> {
            loads.incrementAndGet();
            return List.of();
        });
        assertEquals(1, loads.get());

        cache.invalidateTenant(tenantId);
        cache.getEntitlements(tenantId, () -> {
            loads.incrementAndGet();
            return List.of();
        });
        assertEquals(2, loads.get());
    }
}
