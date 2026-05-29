package com.yourcompany.erp.platform.provisioning.application;

import com.yourcompany.erp.platform.tenants.application.policy.TenantProvisioningPolicy;
import com.yourcompany.erp.platform.tenants.domain.Tenant;
import com.yourcompany.erp.platform.tenants.domain.event.TenantProvisioningStartedEvent;
import com.yourcompany.erp.platform.tenants.internal.TenantInternalApi;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TenantProvisioningService {

    private final TenantProvisioningOrchestrator orchestrator;
    private final TenantProvisioningPolicy provisioningPolicy;
    private final TenantInternalApi tenantInternalApi;

    @Transactional
    public Tenant startProvisioning(Tenant tenant) {
        return startProvisioning(tenant, null);
    }

    @Transactional
    public Tenant startProvisioning(Tenant tenant, String planCode) {
        if (!provisioningPolicy.canStartProvisioning(tenant)
                && !provisioningPolicy.canRetryProvisioning(tenant)) {
            return tenant;
        }
        tenantInternalApi.publishEvent(new TenantProvisioningStartedEvent(tenant.getId()), tenant.getId());
        return orchestrator.provision(tenant, planCode);
    }
}
