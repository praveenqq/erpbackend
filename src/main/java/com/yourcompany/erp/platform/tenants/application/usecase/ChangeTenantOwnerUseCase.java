package com.yourcompany.erp.platform.tenants.application.usecase;

import com.yourcompany.erp.platform.tenants.domain.Tenant;
import com.yourcompany.erp.platform.tenants.infrastructure.cache.TenantLookupCache;
import com.yourcompany.erp.platform.tenants.infrastructure.persistence.TenantPersistence;
import com.yourcompany.erp.security.currentuser.CurrentUserProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class ChangeTenantOwnerUseCase {

    private final TenantPersistence tenantPersistence;
    private final TenantLookupCache tenantLookupCache;
    private final CurrentUserProvider currentUserProvider;

    @Transactional
    public Tenant execute(UUID tenantId, UUID ownerUserId) {
        Tenant tenant = tenantPersistence.getById(tenantId);
        tenant.changeOwner(ownerUserId);
        currentUserProvider.getCurrentUser().ifPresent(u -> tenant.recordUpdatedBy(u.userId()));
        Tenant saved = tenantPersistence.save(tenant);
        tenantLookupCache.invalidate(saved);
        tenantLookupCache.put(saved);
        return saved;
    }
}
