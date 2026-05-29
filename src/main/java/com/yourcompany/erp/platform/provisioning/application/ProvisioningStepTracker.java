package com.yourcompany.erp.platform.provisioning.application;

import com.yourcompany.erp.platform.provisioning.infrastructure.persistence.TenantProvisioningJobJpaEntity;
import com.yourcompany.erp.platform.provisioning.infrastructure.persistence.TenantProvisioningJobRepository;
import com.yourcompany.erp.platform.provisioning.infrastructure.persistence.TenantProvisioningStepJpaEntity;
import com.yourcompany.erp.platform.provisioning.infrastructure.persistence.TenantProvisioningStepRepository;
import com.yourcompany.erp.platform.provisioning.infrastructure.persistence.TenantSetupProgressJpaEntity;
import com.yourcompany.erp.platform.provisioning.infrastructure.persistence.TenantSetupProgressRepository;
import com.yourcompany.erp.platform.tenants.domain.ProvisioningStep;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class ProvisioningStepTracker {

    private final TenantProvisioningJobRepository jobRepository;
    private final TenantProvisioningStepRepository stepRepository;
    private final TenantSetupProgressRepository setupProgressRepository;

    public void startStep(UUID tenantId, ProvisioningStep step) {
        TenantProvisioningJobJpaEntity job = jobRepository.findByTenantId(tenantId).orElseThrow();
        TenantProvisioningStepJpaEntity entity = stepRepository.findByTenantIdAndStepCode(tenantId, step.name())
                .orElseGet(() -> {
                    TenantProvisioningStepJpaEntity s = new TenantProvisioningStepJpaEntity();
                    s.setTenantId(tenantId);
                    s.setJobId(job.getId());
                    s.setStepCode(step.name());
                    return s;
                });
        entity.setStatus("RUNNING");
        entity.setStartedAt(Instant.now());
        stepRepository.save(entity);
    }

    public void completeStep(UUID tenantId, ProvisioningStep step) {
        stepRepository.findByTenantIdAndStepCode(tenantId, step.name()).ifPresent(entity -> {
            entity.setStatus("COMPLETED");
            entity.setCompletedAt(Instant.now());
            stepRepository.save(entity);
            updateProgress(tenantId);
        });
    }

    public void failStep(UUID tenantId, ProvisioningStep step, String reason) {
        stepRepository.findByTenantIdAndStepCode(tenantId, step.name()).ifPresent(entity -> {
            entity.setStatus("FAILED");
            entity.setFailureReason(reason);
            stepRepository.save(entity);
        });
    }

    private void updateProgress(UUID tenantId) {
        long completed = stepRepository.findByTenantIdOrderByCreatedAtAsc(tenantId).stream()
                .filter(s -> "COMPLETED".equals(s.getStatus()))
                .count();
        int percent = (int) Math.min(100, (completed * 100) / ProvisioningStep.values().length);
        TenantSetupProgressJpaEntity progress = setupProgressRepository.findByTenantId(tenantId)
                .orElseGet(() -> {
                    TenantSetupProgressJpaEntity p = new TenantSetupProgressJpaEntity();
                    p.setTenantId(tenantId);
                    return p;
                });
        progress.setSetupProgressPercent(percent);
        setupProgressRepository.save(progress);
    }
}
