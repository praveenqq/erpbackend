package com.yourcompany.erp.platform.provisioning.application.usecase;

import com.yourcompany.erp.platform.provisioning.application.TenantProvisioningService;
import com.yourcompany.erp.platform.tenants.domain.Tenant;
import com.yourcompany.erp.platform.tenants.internal.TenantInternalApi;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class ProvisionTenantWorkspaceUseCase {

    private final TenantInternalApi tenantInternalApi;
    private final TenantProvisioningService provisioningService;

    @Transactional
    public Tenant execute(UUID tenantId) {
        Tenant tenant = tenantInternalApi.getById(tenantId);
        return provisioningService.startProvisioning(tenant);
    }
}
