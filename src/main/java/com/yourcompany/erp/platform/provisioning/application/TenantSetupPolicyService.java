package com.yourcompany.erp.platform.provisioning.application;

import com.yourcompany.erp.platform.moduleaccess.application.TechnicalModuleRegistry;
import com.yourcompany.erp.platform.moduleaccess.domain.ModuleCode;
import com.yourcompany.erp.platform.moduleaccess.domain.ModuleDefinition;
import com.yourcompany.erp.platform.provisioning.application.dto.TenantSetupProgressView;
import com.yourcompany.erp.platform.provisioning.infrastructure.persistence.TenantSetupProgressRepository;
import com.yourcompany.erp.platform.tenants.domain.TenantSetupStatus;
import com.yourcompany.erp.platform.tenants.internal.TenantInternalApi;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class TenantSetupPolicyService {

    private final TenantSetupProgressRepository setupProgressRepository;
    private final TenantInternalApi tenantInternalApi;
    private final TechnicalModuleRegistry moduleRegistry;
    private final TenantSetupWizardService setupWizardService;

    public TenantSetupPolicyService(
            TenantSetupProgressRepository setupProgressRepository,
            @Lazy TenantInternalApi tenantInternalApi,
            TechnicalModuleRegistry moduleRegistry,
            TenantSetupWizardService setupWizardService) {
        this.setupProgressRepository = setupProgressRepository;
        this.tenantInternalApi = tenantInternalApi;
        this.moduleRegistry = moduleRegistry;
        this.setupWizardService = setupWizardService;
    }

    @Transactional(readOnly = true)
    public boolean isMinimumSetupComplete(UUID tenantId) {
        var tenant = tenantInternalApi.getById(tenantId);
        if (tenant.getSetupStatus() != TenantSetupStatus.COMPLETED) {
            return false;
        }
        return setupProgressRepository.findByTenantId(tenantId)
                .map(p -> setupWizardService.getProgress(tenantId).minimumSetupComplete())
                .orElse(tenant.getSetupStatus() == TenantSetupStatus.COMPLETED);
    }

    @Transactional(readOnly = true)
    public boolean requiresSetupForModule(ModuleCode moduleCode) {
        return moduleRegistry.find(moduleCode)
                .map(ModuleDefinition::paid)
                .orElse(true);
    }

    @Transactional(readOnly = true)
    public TenantSetupProgressView getSetupProgress(UUID tenantId) {
        return setupWizardService.getProgress(tenantId);
    }
}
