package com.yourcompany.erp.platform.tenants.application.policy;

import com.yourcompany.erp.platform.tenants.domain.Tenant;
import com.yourcompany.erp.platform.tenants.domain.TenantSetupStatus;
import com.yourcompany.erp.platform.tenants.domain.TenantStatus;
import org.springframework.stereotype.Component;

@Component
public class TenantProvisioningPolicy {

    public boolean canStartProvisioning(Tenant tenant) {
        return tenant.getStatus() == TenantStatus.PENDING
                && tenant.getSetupStatus() != TenantSetupStatus.IN_PROGRESS;
    }

    public boolean canRetryProvisioning(Tenant tenant) {
        return tenant.getSetupStatus() == TenantSetupStatus.FAILED
                || tenant.getSetupStatus() == TenantSetupStatus.NOT_STARTED;
    }

    public boolean isProvisioningComplete(Tenant tenant) {
        return tenant.getSetupStatus() == TenantSetupStatus.COMPLETED;
    }
}
