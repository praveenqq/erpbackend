package com.yourcompany.erp.platform.provisioning.application;

import com.yourcompany.erp.platform.tenants.domain.ProvisioningStep;
import com.yourcompany.erp.platform.tenants.domain.Tenant;
import com.yourcompany.erp.platform.tenants.domain.event.TenantProvisioningCompletedEvent;
import com.yourcompany.erp.platform.tenants.internal.TenantInternalApi;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class TenantProvisioningOrchestrator {

    private static final List<ProvisioningStep> STEPS = Arrays.asList(
            ProvisioningStep.CREATE_SUBSCRIPTION,
            ProvisioningStep.ENABLE_MODULES,
            ProvisioningStep.CREATE_COMPANY,
            ProvisioningStep.SEED_ORG_DEFAULTS,
            ProvisioningStep.SEED_ROLES,
            ProvisioningStep.SEED_PERMISSIONS,
            ProvisioningStep.CREATE_ADMIN_USER,
            ProvisioningStep.CREATE_ADMIN_MEMBERSHIP,
            ProvisioningStep.SEED_WORKFLOW_TEMPLATES,
            ProvisioningStep.SEED_SETTINGS,
            ProvisioningStep.SEED_NUMBERING_SERIES);

    private final ProvisioningStepExecutor stepExecutor;
    private final TenantInternalApi tenantInternalApi;
    private final TenantSetupWizardService setupWizardService;

    @Transactional
    public Tenant provision(Tenant tenant) {
        return provision(tenant, null);
    }

    @Transactional
    public Tenant provision(Tenant tenant, String planCode) {
        stepExecutor.createJob(tenant.getId(), planCode);
        stepExecutor.markInProgress(tenant.getId());
        try {
            tenant.startProvisioning();
            tenant = tenantInternalApi.save(tenant);
            for (ProvisioningStep step : STEPS) {
                stepExecutor.executeStep(tenant, step);
            }
            tenant = tenantInternalApi.getById(tenant.getId());
            tenant.markProvisioned();
            tenant.activate();
            tenant = tenantInternalApi.save(tenant);
            stepExecutor.markCompleted(tenant.getId());
            setupWizardService.initializeWizardSteps(tenant.getId());
            tenantInternalApi.publishEvent(new TenantProvisioningCompletedEvent(tenant.getId()), tenant.getId());
            log.info("Tenant provisioning completed for {}", tenant.getId());
            return tenant;
        } catch (Exception ex) {
            log.error("Tenant provisioning failed for {}", tenant.getId(), ex);
            tenantInternalApi.recordProvisioningFailure(tenant.getId());
            stepExecutor.markFailed(tenant.getId(), ex.getMessage());
            tenant.markProvisioningFailed(ex.getMessage());
            return tenantInternalApi.save(tenant);
        }
    }

    @Transactional
    public Tenant retry(Tenant tenant) {
        return provision(tenant);
    }
}
