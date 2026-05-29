package com.yourcompany.erp.platform.moduleaccess.internal;

import com.yourcompany.erp.platform.moduleaccess.application.EntitlementCacheService;
import com.yourcompany.erp.platform.moduleaccess.domain.EntitlementSource;
import com.yourcompany.erp.platform.moduleaccess.domain.ModuleAccessStatus;
import com.yourcompany.erp.platform.moduleaccess.domain.ModuleCode;
import com.yourcompany.erp.platform.moduleaccess.infrastructure.persistence.TenantModuleEntitlementJpaEntity;
import com.yourcompany.erp.platform.moduleaccess.infrastructure.persistence.TenantModuleEntitlementRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class ModuleAccessInternalApi {

    private final TenantModuleEntitlementRepository entitlementRepository;
    private final EntitlementCacheService entitlementCacheService;

    public List<ModuleCode> listModuleCodes(UUID tenantId) {
        return entitlementRepository.findByTenantId(tenantId).stream()
                .map(TenantModuleEntitlementJpaEntity::getModuleCode)
                .toList();
    }

    public Optional<ModuleAccessStatus> findModuleStatus(UUID tenantId, ModuleCode moduleCode) {
        return entitlementRepository.findByTenantIdAndModuleCode(tenantId, moduleCode)
                .map(TenantModuleEntitlementJpaEntity::getStatus);
    }

    public Map<String, Long> countTenantsByModuleStatus(List<ModuleAccessStatus> statuses) {
        Map<String, Long> moduleAdoption = new LinkedHashMap<>();
        entitlementRepository.countTenantsByModuleStatus(statuses)
                .forEach(row -> moduleAdoption.put(String.valueOf(row[0]), (Long) row[1]));
        return moduleAdoption;
    }

    public List<ModuleCode> enabledModuleCodes(UUID tenantId, Instant now) {
        return entitlementRepository.findByTenantId(tenantId).stream()
                .filter(e -> e.getStatus().grantsAccessAt(now, e.getEndsAt(), e.getGraceUntil()))
                .map(TenantModuleEntitlementJpaEntity::getModuleCode)
                .toList();
    }

    public void syncPlanEntitlements(UUID tenantId, UUID subscriptionId, Set<ModuleCode> allowed,
                                     ModuleAccessStatus accessStatus, Instant trialEnd) {
        for (ModuleCode code : allowed) {
            upsertEntitlement(tenantId, code, accessStatus, trialEnd);
        }
        entitlementRepository.findByTenantId(tenantId).forEach(ent -> {
            if (!allowed.contains(ent.getModuleCode())) {
                ent.setStatus(ModuleAccessStatus.DISABLED);
                entitlementRepository.save(ent);
            }
        });
        entitlementCacheService.invalidateTenant(tenantId);
    }

    public List<ModuleEntitlementSnapshot> listEntitlementSnapshots(UUID tenantId) {
        return entitlementRepository.findByTenantId(tenantId).stream()
                .map(e -> new ModuleEntitlementSnapshot(
                        e.getTenantId(), e.getModuleCode(), e.getStatus()))
                .toList();
    }

    public record ModuleEntitlementSnapshot(
            UUID tenantId,
            ModuleCode moduleCode,
            ModuleAccessStatus status) {
    }

    public void invalidateTenantCache(UUID tenantId) {
        entitlementCacheService.invalidateTenant(tenantId);
    }

    private void upsertEntitlement(UUID tenantId, ModuleCode code, ModuleAccessStatus status, Instant trialEnd) {
        TenantModuleEntitlementJpaEntity ent = entitlementRepository
                .findByTenantIdAndModuleCode(tenantId, code)
                .orElseGet(() -> {
                    TenantModuleEntitlementJpaEntity created = new TenantModuleEntitlementJpaEntity();
                    created.setTenantId(tenantId);
                    created.setModuleCode(code);
                    return created;
                });
        ent.setStatus(status);
        ent.setSource(EntitlementSource.PLAN);
        if (status == ModuleAccessStatus.TRIAL && trialEnd != null) {
            ent.setEndsAt(trialEnd);
        }
        entitlementRepository.save(ent);
    }
}
