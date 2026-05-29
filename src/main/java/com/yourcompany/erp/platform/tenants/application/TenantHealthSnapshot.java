package com.yourcompany.erp.platform.tenants.application;

import com.yourcompany.erp.platform.tenants.domain.TenantSetupStatus;
import com.yourcompany.erp.platform.tenants.domain.TenantStatus;

import java.util.UUID;

public record TenantHealthSnapshot(
        UUID tenantId,
        TenantStatus tenantStatus,
        TenantSetupStatus setupStatus,
        String healthStatus,
        boolean subscriptionActive,
        TenantSetupStatus provisioningJobStatus,
        String lastProvisioningError) {
}
