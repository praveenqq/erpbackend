package com.yourcompany.erp.platform.tenants.application.usecase;

import com.yourcompany.erp.platform.tenants.domain.Tenant;
import com.yourcompany.erp.platform.tenants.domain.event.TenantResumedEvent;
import com.yourcompany.erp.platform.tenants.infrastructure.cache.TenantLookupCache;
import com.yourcompany.erp.platform.tenants.infrastructure.messaging.TenantEventPublisher;
import com.yourcompany.erp.platform.tenants.infrastructure.persistence.TenantPersistence;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class ResumeTenantUseCase {

    private final TenantPersistence tenantPersistence;
    private final TenantEventPublisher eventPublisher;
    private final TenantLookupCache tenantLookupCache;

    @Transactional
    public Tenant execute(UUID tenantId) {
        Tenant tenant = tenantPersistence.getById(tenantId);
        tenant.resume();
        tenant = tenantPersistence.save(tenant);
        tenantLookupCache.invalidate(tenant);
        tenantLookupCache.put(tenant);
        eventPublisher.publish(new TenantResumedEvent(tenantId), tenantId);
        return tenant;
    }
}
