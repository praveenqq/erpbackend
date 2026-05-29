package com.yourcompany.erp.platform.provisioning.internal;

import com.yourcompany.erp.common.exception.ResourceNotFoundException;
import com.yourcompany.erp.platform.moduleaccess.domain.ModuleCode;
import com.yourcompany.erp.platform.provisioning.application.TenantSetupPolicyService;
import com.yourcompany.erp.platform.provisioning.application.dto.TenantSetupProgressView;
import com.yourcompany.erp.platform.provisioning.infrastructure.persistence.TenantProvisioningJobRepository;
import com.yourcompany.erp.platform.tenants.domain.ProvisioningStep;
import com.yourcompany.erp.platform.tenants.domain.TenantSetupStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class ProvisioningInternalApi {

    private final TenantSetupPolicyService tenantSetupPolicyService;
    private final TenantProvisioningJobRepository provisioningJobRepository;

    public boolean isMinimumSetupComplete(UUID tenantId) {
        return tenantSetupPolicyService.isMinimumSetupComplete(tenantId);
    }

    public TenantSetupProgressView getSetupProgress(UUID tenantId) {
        return tenantSetupPolicyService.getSetupProgress(tenantId);
    }

    public boolean requiresSetupForModule(ModuleCode moduleCode) {
        return tenantSetupPolicyService.requiresSetupForModule(moduleCode);
    }

    public Optional<ProvisioningJobSnapshot> findJobByTenantId(UUID tenantId) {
        return provisioningJobRepository.findByTenantId(tenantId).map(this::toSnapshot);
    }

    public long countFailedProvisioningJobs() {
        return provisioningJobRepository.countByStatus(TenantSetupStatus.FAILED);
    }

    public ProvisioningJobSnapshot getProvisioningJob(UUID tenantId) {
        return provisioningJobRepository.findByTenantId(tenantId)
                .map(this::toSnapshot)
                .orElseThrow(() -> new ResourceNotFoundException("ProvisioningJob for tenant", tenantId));
    }

    private ProvisioningJobSnapshot toSnapshot(
            com.yourcompany.erp.platform.provisioning.infrastructure.persistence.TenantProvisioningJobJpaEntity job) {
        return new ProvisioningJobSnapshot(
                job.getTenantId(),
                job.getStatus(),
                job.getCurrentStep(),
                job.getLastError(),
                job.getAttemptCount());
    }

    public record ProvisioningJobSnapshot(
            UUID tenantId,
            TenantSetupStatus status,
            ProvisioningStep currentStep,
            String lastError,
            int attemptCount) {
    }
}
