package com.yourcompany.erp.platform.tenants.internal;

import com.yourcompany.erp.platform.tenants.domain.Tenant;
import com.yourcompany.erp.platform.tenants.domain.TenantStatus;
import com.yourcompany.erp.platform.tenants.infrastructure.cache.TenantLookupCache;
import com.yourcompany.erp.platform.tenants.infrastructure.messaging.TenantEventPublisher;
import com.yourcompany.erp.platform.tenants.infrastructure.observability.TenantMetricsRecorder;
import com.yourcompany.erp.platform.tenants.infrastructure.persistence.TenantPersistence;
import com.yourcompany.erp.platform.tenants.infrastructure.persistence.TenantRepository;
import com.yourcompany.erp.sharedkernel.events.DomainEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class TenantInternalApi {

    private final TenantPersistence tenantPersistence;
    private final TenantLookupCache tenantLookupCache;
    private final TenantRepository tenantRepository;
    private final TenantEventPublisher tenantEventPublisher;
    private final TenantMetricsRecorder tenantMetricsRecorder;

    public Tenant getById(UUID tenantId) {
        return tenantPersistence.getById(tenantId);
    }

    public Tenant save(Tenant tenant) {
        return tenantPersistence.save(tenant);
    }

    public Optional<Tenant> findBySlug(String slug) {
        return tenantPersistence.findBySlug(slug);
    }

    public Optional<Tenant> lookupBySlug(String slug) {
        return tenantLookupCache.getBySlug(slug);
    }

    public void updateOwnerUserIdIfAbsent(UUID tenantId, UUID ownerUserId) {
        tenantRepository.findById(tenantId).ifPresent(entity -> {
            if (entity.getOwnerUserId() == null) {
                entity.setOwnerUserId(ownerUserId);
                tenantRepository.save(entity);
            }
        });
    }

    public void publishEvent(DomainEvent event, UUID tenantId) {
        tenantEventPublisher.publish(event, tenantId);
    }

    public void recordProvisioningFailure(UUID tenantId) {
        tenantMetricsRecorder.recordProvisioningFailure(tenantId);
    }

    public void recordTenantRequest(UUID tenantId, int statusCode) {
        tenantMetricsRecorder.recordTenantRequest(tenantId, statusCode);
    }

    public long countTenants() {
        return tenantRepository.count();
    }

    public long countByStatus(TenantStatus status) {
        return tenantRepository.countByStatus(status);
    }
}
