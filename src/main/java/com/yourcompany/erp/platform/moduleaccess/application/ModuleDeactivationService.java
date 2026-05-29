package com.yourcompany.erp.platform.moduleaccess.application;

import com.yourcompany.erp.common.exception.BusinessException;
import com.yourcompany.erp.platform.moduleaccess.domain.AccessMode;
import com.yourcompany.erp.platform.moduleaccess.domain.ModuleAccessStatus;
import com.yourcompany.erp.platform.moduleaccess.domain.ModuleCode;
import com.yourcompany.erp.platform.moduleaccess.infrastructure.persistence.TenantModuleEntitlementJpaEntity;
import com.yourcompany.erp.platform.moduleaccess.infrastructure.persistence.TenantModuleEntitlementRepository;
import com.yourcompany.erp.platform.tenants.internal.TenantInternalApi;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ModuleDeactivationService {

    private final TenantInternalApi tenantInternalApi;
    private final TenantModuleEntitlementRepository entitlementRepository;
    private final ModuleDependencyGraphService dependencyGraphService;
    private final EntitlementService entitlementService;
    private final ModuleProvisioningRegistry provisioningRegistry;
    private final EntitlementAuditService auditService;
    private final EntitlementCacheService cacheService;

    @Transactional
    public TenantModuleEntitlementJpaEntity scheduleDeactivation(UUID tenantId, ModuleCode moduleCode,
                                                                 UUID actorId, String reason) {
        tenantInternalApi.getById(tenantId);
        dependencyGraphService.assertCanDeactivate(moduleCode, entitlementService, tenantId);

        TenantModuleEntitlementJpaEntity ent = entitlementRepository
                .findByTenantIdAndModuleCode(tenantId, moduleCode)
                .orElseThrow(() -> new BusinessException("MODULE_NOT_ENABLED",
                        "Module is not enabled: " + moduleCode));

        String oldStatus = ent.getStatus().name();
        ent.setStatus(ModuleAccessStatus.PENDING_DEACTIVATION);
        ent.setReason(reason);
        ent.setDisabledBy(actorId);
        TenantModuleEntitlementJpaEntity saved = entitlementRepository.save(ent);
        auditService.recordModuleChange(tenantId, moduleCode, "MODULE_PENDING_DEACTIVATION",
                oldStatus, ModuleAccessStatus.PENDING_DEACTIVATION.name(), ent.getSource(), actorId, reason);
        cacheService.invalidateTenant(tenantId);
        return saved;
    }

    @Transactional
    public TenantModuleEntitlementJpaEntity deactivate(UUID tenantId, ModuleCode moduleCode,
                                                       boolean enterpriseOverride, UUID actorId,
                                                       String reason) {
        if (!enterpriseOverride) {
            throw new BusinessException("MODULE_DISABLE_REQUIRES_OVERRIDE",
                    "Disabling modules requires enterprise override");
        }
        tenantInternalApi.getById(tenantId);
        dependencyGraphService.assertCanDeactivate(moduleCode, entitlementService, tenantId);

        TenantModuleEntitlementJpaEntity ent = entitlementRepository
                .findByTenantIdAndModuleCode(tenantId, moduleCode)
                .orElseGet(() -> {
                    TenantModuleEntitlementJpaEntity created = new TenantModuleEntitlementJpaEntity();
                    created.setTenantId(tenantId);
                    created.setModuleCode(moduleCode);
                    return created;
                });

        String oldStatus = ent.getStatus() != null ? ent.getStatus().name() : null;
        ent.setStatus(ModuleAccessStatus.DISABLED);
        ent.setAccessMode(AccessMode.NO_ACCESS);
        ent.setDisabledBy(actorId);
        ent.setReason(reason);
        provisioningRegistry.deprovision(tenantId, moduleCode);
        TenantModuleEntitlementJpaEntity saved = entitlementRepository.save(ent);
        auditService.recordModuleChange(tenantId, moduleCode, "MODULE_DISABLED", oldStatus,
                ModuleAccessStatus.DISABLED.name(), ent.getSource(), actorId, reason);
        cacheService.invalidateTenant(tenantId);
        return saved;
    }

    @Transactional
    public TenantModuleEntitlementJpaEntity setReadOnlyHistorical(UUID tenantId, ModuleCode moduleCode,
                                                                  UUID actorId, String reason) {
        TenantModuleEntitlementJpaEntity ent = entitlementRepository
                .findByTenantIdAndModuleCode(tenantId, moduleCode)
                .orElseThrow(() -> new BusinessException("MODULE_NOT_ENABLED",
                        "Module is not enabled: " + moduleCode));
        ent.setAccessMode(AccessMode.HISTORICAL_READ_ONLY);
        ent.setReason(reason);
        ent.setDisabledBy(actorId);
        TenantModuleEntitlementJpaEntity saved = entitlementRepository.save(ent);
        auditService.recordModuleChange(tenantId, moduleCode, "MODULE_READ_ONLY", null,
                AccessMode.HISTORICAL_READ_ONLY.name(), ent.getSource(), actorId, reason);
        cacheService.invalidateTenant(tenantId);
        return saved;
    }
}
