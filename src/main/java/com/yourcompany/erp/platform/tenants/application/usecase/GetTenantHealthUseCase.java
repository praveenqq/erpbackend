package com.yourcompany.erp.platform.tenants.application.usecase;

import com.yourcompany.erp.platform.provisioning.internal.ProvisioningInternalApi;
import com.yourcompany.erp.platform.subscriptions.application.SubscriptionService;
import com.yourcompany.erp.platform.tenants.application.TenantHealthSnapshot;
import com.yourcompany.erp.platform.tenants.domain.Tenant;
import com.yourcompany.erp.platform.tenants.infrastructure.persistence.TenantPersistence;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class GetTenantHealthUseCase {

    private final TenantPersistence tenantPersistence;
    private final SubscriptionService subscriptionService;
    private final ProvisioningInternalApi provisioningInternalApi;

    @Transactional(readOnly = true)
    public TenantHealthSnapshot execute(UUID tenantId) {
        Tenant tenant = tenantPersistence.getById(tenantId);
        boolean subscriptionActive = subscriptionService.isActive(tenantId);
        var job = provisioningInternalApi.findJobByTenantId(tenantId).orElse(null);
        String healthStatus = resolveHealth(tenant, subscriptionActive, job != null ? job.lastError() : null);
        return new TenantHealthSnapshot(
                tenantId,
                tenant.getStatus(),
                tenant.getSetupStatus(),
                healthStatus,
                subscriptionActive,
                job != null ? job.status() : null,
                job != null ? job.lastError() : null);
    }

    private String resolveHealth(Tenant tenant, boolean subscriptionActive, String lastError) {
        if (lastError != null) {
            return "DEGRADED";
        }
        if (!tenant.isOperational()) {
            return "UNHEALTHY";
        }
        if (!subscriptionActive && tenant.getType() != com.yourcompany.erp.platform.tenants.domain.TenantType.INTERNAL) {
            return "WARNING";
        }
        return "HEALTHY";
    }
}
