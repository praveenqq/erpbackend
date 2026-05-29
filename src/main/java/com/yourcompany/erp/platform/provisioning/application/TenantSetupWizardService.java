package com.yourcompany.erp.platform.provisioning.application;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.yourcompany.erp.common.exception.BusinessException;
import com.yourcompany.erp.platform.audit.application.TenantLifecycleAuditHandler;
import com.yourcompany.erp.platform.provisioning.application.dto.TenantSetupProgressView;
import com.yourcompany.erp.platform.provisioning.domain.TenantSetupStep;
import com.yourcompany.erp.platform.provisioning.infrastructure.persistence.TenantSetupProgressJpaEntity;
import com.yourcompany.erp.platform.provisioning.infrastructure.persistence.TenantSetupProgressRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TenantSetupWizardService {

    private final TenantSetupProgressRepository setupProgressRepository;
    private final TenantLifecycleAuditHandler auditHandler;
    private final ObjectMapper objectMapper;

    @Transactional(readOnly = true)
    public TenantSetupProgressView getProgress(UUID tenantId) {
        return setupProgressRepository.findByTenantId(tenantId)
                .map(this::toView)
                .orElse(TenantSetupProgressView.empty());
    }

    @Transactional
    public TenantSetupProgressView completeStep(UUID tenantId, TenantSetupStep step, UUID actorUserId) {
        TenantSetupProgressJpaEntity progress = setupProgressRepository.findByTenantId(tenantId)
                .orElseGet(() -> initializeWizardStepsInternal(tenantId));
        List<String> completed = new ArrayList<>(readJson(progress.getCompletedStepsJson()));
        List<String> pending = new ArrayList<>(readJson(progress.getPendingStepsJson()));
        List<String> blocking = new ArrayList<>(readJson(progress.getBlockingStepsJson()));

        if (!completed.contains(step.name())) {
            completed.add(step.name());
        }
        pending.remove(step.name());
        blocking.remove(step.name());

        progress.setCompletedStepsJson(writeJson(completed));
        progress.setPendingStepsJson(writeJson(pending));
        progress.setBlockingStepsJson(writeJson(blocking));
        progress.setSetupProgressPercent(calculatePercent(completed));
        setupProgressRepository.save(progress);

        auditHandler.record(tenantId, actorUserId, "SETUP_STEP_COMPLETED", step.name(), null);
        return toView(progress);
    }

    @Transactional
    public void initializeWizardSteps(UUID tenantId) {
        initializeWizardStepsInternal(tenantId);
    }

    private TenantSetupProgressJpaEntity initializeWizardStepsInternal(UUID tenantId) {
        TenantSetupProgressJpaEntity progress = setupProgressRepository.findByTenantId(tenantId)
                .orElseGet(() -> {
                    TenantSetupProgressJpaEntity p = new TenantSetupProgressJpaEntity();
                    p.setTenantId(tenantId);
                    return p;
                });
        List<String> completed = List.of(
                TenantSetupStep.COMPANY_PROFILE.name(),
                TenantSetupStep.BRANCHES.name(),
                TenantSetupStep.DEPARTMENTS.name());
        List<String> allSteps = Arrays.stream(TenantSetupStep.values())
                .map(Enum::name)
                .toList();
        List<String> pending = allSteps.stream().filter(s -> !completed.contains(s)).toList();
        List<String> blocking = Arrays.stream(TenantSetupStep.values())
                .filter(TenantSetupStep::isBlocking)
                .map(Enum::name)
                .filter(s -> !completed.contains(s))
                .toList();
        progress.setCompletedStepsJson(writeJson(completed));
        progress.setPendingStepsJson(writeJson(pending));
        progress.setBlockingStepsJson(writeJson(blocking));
        progress.setSetupProgressPercent(calculatePercent(completed));
        return setupProgressRepository.save(progress);
    }

    @Transactional(readOnly = true)
    public void assertStepAllowed(UUID tenantId, TenantSetupStep step) {
        TenantSetupProgressView progress = getProgress(tenantId);
        if (progress.completedSteps().contains(step.name())) {
            throw new BusinessException("SETUP_STEP_ALREADY_COMPLETED", "Setup step already completed");
        }
    }

    private TenantSetupProgressView toView(TenantSetupProgressJpaEntity entity) {
        List<String> completed = readJson(entity.getCompletedStepsJson());
        List<String> pending = readJson(entity.getPendingStepsJson());
        List<String> blocking = readJson(entity.getBlockingStepsJson());
        return TenantSetupProgressView.of(entity.getSetupProgressPercent(), completed, pending, blocking);
    }

    private int calculatePercent(List<String> completed) {
        int total = TenantSetupStep.values().length;
        return total == 0 ? 0 : (int) Math.min(100, (completed.size() * 100L) / total);
    }

    private List<String> readJson(String json) {
        try {
            if (json == null || json.isBlank()) {
                return new ArrayList<>();
            }
            return new ArrayList<>(objectMapper.readValue(json, new TypeReference<>() { }));
        } catch (Exception ex) {
            return new ArrayList<>();
        }
    }

    private String writeJson(List<String> values) {
        try {
            return objectMapper.writeValueAsString(values);
        } catch (Exception ex) {
            return "[]";
        }
    }
}
