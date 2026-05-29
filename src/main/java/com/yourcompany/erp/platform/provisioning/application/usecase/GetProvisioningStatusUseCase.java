package com.yourcompany.erp.platform.provisioning.application.usecase;

import com.yourcompany.erp.common.exception.ResourceNotFoundException;
import com.yourcompany.erp.platform.provisioning.api.dto.ProvisioningStatusResponse;
import com.yourcompany.erp.platform.provisioning.infrastructure.persistence.TenantProvisioningJobRepository;
import com.yourcompany.erp.platform.provisioning.infrastructure.persistence.TenantProvisioningStepRepository;
import com.yourcompany.erp.platform.provisioning.infrastructure.persistence.TenantSetupProgressRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class GetProvisioningStatusUseCase {

    private final TenantProvisioningJobRepository jobRepository;
    private final TenantProvisioningStepRepository stepRepository;
    private final TenantSetupProgressRepository setupProgressRepository;

    @Transactional(readOnly = true)
    public ProvisioningStatusResponse execute(UUID tenantId) {
        var job = jobRepository.findByTenantId(tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("ProvisioningJob for tenant", tenantId));
        int progress = setupProgressRepository.findByTenantId(tenantId)
                .map(p -> p.getSetupProgressPercent())
                .orElse(0);
        var steps = stepRepository.findByTenantIdOrderByCreatedAtAsc(tenantId).stream()
                .map(s -> ProvisioningStatusResponse.StepStatus.builder()
                        .stepCode(s.getStepCode())
                        .status(s.getStatus())
                        .failureReason(s.getFailureReason())
                        .startedAt(s.getStartedAt())
                        .completedAt(s.getCompletedAt())
                        .build())
                .toList();
        return ProvisioningStatusResponse.builder()
                .tenantId(tenantId)
                .jobId(job.getId())
                .status(job.getStatus().name())
                .currentStep(job.getCurrentStep() != null ? job.getCurrentStep().name() : null)
                .setupProgressPercent(progress)
                .steps(steps)
                .lastError(job.getLastError())
                .startedAt(job.getStartedAt())
                .completedAt(job.getCompletedAt())
                .build();
    }
}
