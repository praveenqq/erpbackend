package com.yourcompany.erp.platform.moduleaccess.application;

import com.yourcompany.erp.common.exception.BusinessException;
import com.yourcompany.erp.platform.moduleaccess.domain.AccessMode;
import com.yourcompany.erp.platform.moduleaccess.domain.EntitlementSource;
import com.yourcompany.erp.platform.moduleaccess.domain.ModuleAccessStatus;
import com.yourcompany.erp.platform.moduleaccess.domain.ModuleCode;
import com.yourcompany.erp.platform.moduleaccess.infrastructure.persistence.TenantModuleEntitlementJpaEntity;
import com.yourcompany.erp.platform.moduleaccess.infrastructure.persistence.TenantModuleEntitlementRepository;
import com.yourcompany.erp.platform.subscriptions.internal.SubscriptionInternalApi;
import com.yourcompany.erp.platform.tenants.internal.TenantInternalApi;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ModuleActivationService {

    private final TenantInternalApi tenantInternalApi;
    private final SubscriptionInternalApi subscriptionInternalApi;
    private final TenantModuleEntitlementRepository entitlementRepository;
    private final ModuleDependencyValidator moduleDependencyValidator;
    private final ModuleProvisioningRegistry provisioningRegistry;
    private final EntitlementAuditService auditService;
    private final EntitlementCacheService cacheService;

    @Transactional
    public TenantModuleEntitlementJpaEntity activate(UUID tenantId, ModuleCode moduleCode,
                                                     EntitlementSource source, UUID actorId,
                                                     String reason, Instant endsAt) {
        tenantInternalApi.getById(tenantId);
        subscriptionInternalApi.findCurrentByTenantId(tenantId)
                .filter(s -> s.allowsAccess())
                .orElseThrow(() -> new BusinessException("SUBSCRIPTION_INACTIVE",
                        "Active subscription required to enable modules"));
        moduleDependencyValidator.validateDependenciesMet(tenantId, moduleCode);

        TenantModuleEntitlementJpaEntity ent = entitlementRepository
                .findByTenantIdAndModuleCode(tenantId, moduleCode)
                .orElseGet(() -> {
                    TenantModuleEntitlementJpaEntity created = new TenantModuleEntitlementJpaEntity();
                    created.setTenantId(tenantId);
                    created.setModuleCode(moduleCode);
                    return created;
                });

        String oldStatus = ent.getStatus() != null ? ent.getStatus().name() : null;
        ent.setStatus(ModuleAccessStatus.ENABLED);
        ent.setAccessMode(AccessMode.FULL_ACCESS);
        ent.setSource(source != null ? source : EntitlementSource.MANUAL_OVERRIDE);
        ent.setEnabledBy(actorId);
        ent.setReason(reason);
        ent.setStartsAt(Instant.now());
        ent.setEndsAt(endsAt);
        ent.setDisabledBy(null);

        provisioningRegistry.provision(tenantId, moduleCode);
        TenantModuleEntitlementJpaEntity saved = entitlementRepository.save(ent);
        auditService.recordModuleChange(tenantId, moduleCode, "MODULE_ENABLED", oldStatus,
                ModuleAccessStatus.ENABLED.name(), saved.getSource(), actorId, reason);
        cacheService.invalidateTenant(tenantId);
        return saved;
    }

    @Transactional
    public TenantModuleEntitlementJpaEntity startTrial(UUID tenantId, ModuleCode moduleCode,
                                                       int trialDays, UUID actorId, String reason) {
        Instant endsAt = Instant.now().plusSeconds(trialDays * 86400L);
        TenantModuleEntitlementJpaEntity ent = activate(tenantId, moduleCode, EntitlementSource.TRIAL,
                actorId, reason, endsAt);
        ent.setStatus(ModuleAccessStatus.TRIAL);
        ent = entitlementRepository.save(ent);
        auditService.recordModuleChange(tenantId, moduleCode, "MODULE_TRIAL_STARTED",
                ModuleAccessStatus.ENABLED.name(), ModuleAccessStatus.TRIAL.name(),
                EntitlementSource.TRIAL, actorId, reason);
        cacheService.invalidateTenant(tenantId);
        return ent;
    }
}
