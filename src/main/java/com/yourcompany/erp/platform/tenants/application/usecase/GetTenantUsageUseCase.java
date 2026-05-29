package com.yourcompany.erp.platform.tenants.application.usecase;

import com.yourcompany.erp.platform.moduleaccess.internal.ModuleAccessInternalApi;
import com.yourcompany.erp.platform.tenants.application.TenantSettingsService;
import com.yourcompany.erp.platform.tenants.application.TenantUsageSnapshot;
import com.yourcompany.erp.platform.tenants.infrastructure.persistence.TenantSettingsJpaEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class GetTenantUsageUseCase {

    private final ModuleAccessInternalApi moduleAccessInternalApi;
    private final TenantSettingsService tenantSettingsService;

    @Transactional(readOnly = true)
    public TenantUsageSnapshot execute(UUID tenantId) {
        long moduleCount = moduleAccessInternalApi.listModuleCodes(tenantId).size();
        TenantSettingsJpaEntity settings = tenantSettingsService.getByTenantId(tenantId);
        int userLimit = settings != null ? settings.getUserLimit() : 50;
        long quota = settings != null ? settings.getFileStorageQuotaMb() : 1024;
        return new TenantUsageSnapshot(tenantId, moduleCount, userLimit, quota);
    }
}
