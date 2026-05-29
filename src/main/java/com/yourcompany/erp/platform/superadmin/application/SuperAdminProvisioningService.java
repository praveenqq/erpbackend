package com.yourcompany.erp.platform.superadmin.application;

import com.yourcompany.erp.platform.provisioning.application.TenantProvisioningOrchestrator;
import com.yourcompany.erp.platform.provisioning.internal.ProvisioningInternalApi;
import com.yourcompany.erp.platform.superadmin.domain.SuperAdminActionType;
import com.yourcompany.erp.platform.tenants.internal.TenantInternalApi;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SuperAdminProvisioningService {

    private final ProvisioningInternalApi provisioningInternalApi;
    private final TenantProvisioningOrchestrator orchestrator;
    private final TenantInternalApi tenantInternalApi;
    private final SuperAdminActionRecorder actionRecorder;

    @Transactional(readOnly = true)
    public ProvisioningInternalApi.ProvisioningJobSnapshot getStatus(UUID tenantId) {
        return provisioningInternalApi.getProvisioningJob(tenantId);
    }

    @Transactional
    public ProvisioningInternalApi.ProvisioningJobSnapshot retry(UUID tenantId, UUID actorId, String reason) {
        var tenant = tenantInternalApi.getById(tenantId);
        orchestrator.retry(tenant);
        actionRecorder.record(actorId, SuperAdminActionType.PROVISIONING_RETRIED, tenantId,
                "PROVISIONING_JOB", tenantId, reason, null, null);
        return provisioningInternalApi.getProvisioningJob(tenantId);
    }
}
