package com.yourcompany.erp.platform.provisioning.application;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.yourcompany.erp.platform.provisioning.infrastructure.persistence.TenantProvisioningJobJpaEntity;
import com.yourcompany.erp.platform.provisioning.infrastructure.persistence.TenantProvisioningJobRepository;
import com.yourcompany.erp.platform.subscriptions.application.SubscriptionEntitlementSyncService;
import com.yourcompany.erp.platform.subscriptions.application.SubscriptionLifecycleService;
import com.yourcompany.erp.platform.plans.internal.PlanInternalApi;
import com.yourcompany.erp.platform.subscriptions.internal.SubscriptionInternalApi;
import com.yourcompany.erp.platform.tenants.application.TenantSettingsService;
import com.yourcompany.erp.platform.tenants.domain.ProvisioningStep;
import com.yourcompany.erp.platform.tenants.domain.Tenant;
import com.yourcompany.erp.platform.tenants.domain.TenantSetupStatus;
import com.yourcompany.erp.platform.tenants.domain.TenantType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class ProvisioningStepExecutor {

    private static final String DEFAULT_PLAN_CODE = "STANDARD";

    private final TenantProvisioningJobRepository jobRepository;
    private final SubscriptionInternalApi subscriptionInternalApi;
    private final PlanInternalApi planInternalApi;
    private final SubscriptionLifecycleService subscriptionLifecycleService;
    private final SubscriptionEntitlementSyncService entitlementSyncService;
    private final TenantSettingsService tenantSettingsService;
    private final TenantWorkspaceProvisioner workspaceProvisioner;
    private final ProvisioningStepTracker stepTracker;
    private final ObjectMapper objectMapper;

    public void executeStep(Tenant tenant, ProvisioningStep step) {
        TenantProvisioningJobJpaEntity job = jobRepository.findByTenantId(tenant.getId())
                .orElseThrow();
        if (isStepCompleted(job, step)) {
            log.debug("Skipping already completed step {} for tenant {}", step, tenant.getId());
            return;
        }
        job.setCurrentStep(step);
        stepTracker.startStep(tenant.getId(), step);
        try {
            switch (step) {
                case CREATE_SUBSCRIPTION -> createSubscription(tenant);
                case ENABLE_MODULES -> enableModulesFromPlan(tenant);
                case CREATE_COMPANY -> workspaceProvisioner.createDefaultCompany(tenant);
                case SEED_ROLES -> workspaceProvisioner.seedDefaultRoles(tenant);
                case SEED_PERMISSIONS -> workspaceProvisioner.seedPermissionsAndBindings(tenant);
                case CREATE_ADMIN_USER -> workspaceProvisioner.createAdminUser(tenant);
                case CREATE_ADMIN_MEMBERSHIP -> workspaceProvisioner.createAdminMemberships(tenant);
                case SEED_ORG_DEFAULTS -> workspaceProvisioner.seedOrgDefaults(tenant);
                case SEED_WORKFLOW_TEMPLATES -> workspaceProvisioner.seedWorkflowTemplates(tenant);
                case SEED_SETTINGS -> seedSettings(tenant);
                case SEED_NUMBERING_SERIES -> workspaceProvisioner.seedNumberingSeries(tenant);
                case MARK_ACTIVE -> { }
                default -> { }
            }
            markStepCompleted(job, step);
            stepTracker.completeStep(tenant.getId(), step);
            jobRepository.save(job);
        } catch (Exception ex) {
            stepTracker.failStep(tenant.getId(), step, ex.getMessage());
            throw ex;
        }
    }

    private void createSubscription(Tenant tenant) {
        if (subscriptionInternalApi.hasCurrentSubscription(tenant.getId())) {
            return;
        }
        String planCode = jobRepository.findByTenantId(tenant.getId())
                .map(TenantProvisioningJobJpaEntity::getPlanCode)
                .filter(code -> code != null && !code.isBlank())
                .orElse(DEFAULT_PLAN_CODE);
        UUID planId = planInternalApi.resolveProvisioningPlanId(planCode);
        if (tenant.getType() == TenantType.TRIAL) {
            subscriptionLifecycleService.startTrial(tenant.getId(), planId, 14, null);
        } else {
            var sub = subscriptionLifecycleService.create(tenant.getId(), planId, null);
            subscriptionLifecycleService.activate(sub.getId(), null);
        }
    }

    private void enableModulesFromPlan(Tenant tenant) {
        subscriptionInternalApi.findCurrentByTenantId(tenant.getId())
                .ifPresent(entitlementSyncService::syncFromSubscription);
    }

    private void seedSettings(Tenant tenant) {
        tenantSettingsService.seedDefaults(tenant.getId(),
                tenant.getDefaultTimezone(), tenant.getDefaultLocale(), tenant.getDefaultCurrency());
    }

    private boolean isStepCompleted(TenantProvisioningJobJpaEntity job, ProvisioningStep step) {
        return getCompletedSteps(job).contains(step.name());
    }

    private void markStepCompleted(TenantProvisioningJobJpaEntity job, ProvisioningStep step) {
        List<String> steps = new ArrayList<>(getCompletedSteps(job));
        if (!steps.contains(step.name())) {
            steps.add(step.name());
        }
        try {
            job.setCompletedStepsJson(objectMapper.writeValueAsString(steps));
        } catch (Exception ex) {
            job.setCompletedStepsJson("[\"" + step.name() + "\"]");
        }
    }

    private List<String> getCompletedSteps(TenantProvisioningJobJpaEntity job) {
        try {
            return objectMapper.readValue(job.getCompletedStepsJson(), new TypeReference<>() { });
        } catch (Exception ex) {
            return new ArrayList<>();
        }
    }

    public TenantProvisioningJobJpaEntity createJob(UUID tenantId) {
        return createJob(tenantId, DEFAULT_PLAN_CODE);
    }

    public TenantProvisioningJobJpaEntity createJob(UUID tenantId, String planCode) {
        return jobRepository.findByTenantId(tenantId).orElseGet(() -> {
            TenantProvisioningJobJpaEntity job = new TenantProvisioningJobJpaEntity();
            job.setTenantId(tenantId);
            job.setStatus(TenantSetupStatus.NOT_STARTED);
            job.setAttemptCount(0);
            job.setPlanCode(planCode != null && !planCode.isBlank() ? planCode : DEFAULT_PLAN_CODE);
            return jobRepository.save(job);
        });
    }

    public void markFailed(UUID tenantId, String error) {
        jobRepository.findByTenantId(tenantId).ifPresent(job -> {
            job.setStatus(TenantSetupStatus.FAILED);
            job.setLastError(error);
            job.setAttemptCount(job.getAttemptCount() + 1);
            jobRepository.save(job);
        });
    }

    public void markInProgress(UUID tenantId) {
        jobRepository.findByTenantId(tenantId).ifPresent(job -> {
            job.setStatus(TenantSetupStatus.IN_PROGRESS);
            job.setStartedAt(Instant.now());
            job.setAttemptCount(job.getAttemptCount() + 1);
            jobRepository.save(job);
        });
    }

    public void markCompleted(UUID tenantId) {
        jobRepository.findByTenantId(tenantId).ifPresent(job -> {
            job.setStatus(TenantSetupStatus.COMPLETED);
            job.setCompletedAt(Instant.now());
            jobRepository.save(job);
        });
    }
}
