package com.yourcompany.erp.platform.moduleaccess.application;

import com.yourcompany.erp.platform.moduleaccess.domain.EntitlementDecision;
import com.yourcompany.erp.platform.moduleaccess.domain.FeatureCode;
import com.yourcompany.erp.platform.moduleaccess.domain.ModuleAccessStatus;
import com.yourcompany.erp.platform.moduleaccess.domain.ModuleCode;
import com.yourcompany.erp.platform.moduleaccess.infrastructure.persistence.TenantModuleEntitlementJpaEntity;
import com.yourcompany.erp.platform.moduleaccess.infrastructure.persistence.TenantModuleEntitlementRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class EntitlementService {

    private final EntitlementDecisionService decisionService;
    private final TenantModuleEntitlementRepository entitlementRepository;
    private final EntitlementCacheService cacheService;

    @Transactional(readOnly = true)
    public boolean isModuleEnabled(UUID tenantId, ModuleCode moduleCode) {
        return decisionService.isModuleAccessible(tenantId, moduleCode);
    }

    @Transactional(readOnly = true)
    public EntitlementDecision evaluate(UUID tenantId, ModuleCode moduleCode) {
        return decisionService.evaluate(tenantId, moduleCode, null);
    }

    @Transactional(readOnly = true)
    public EntitlementDecision evaluateFeature(UUID tenantId, ModuleCode moduleCode, FeatureCode featureCode) {
        return decisionService.evaluate(tenantId, moduleCode, featureCode);
    }

    @Transactional(readOnly = true)
    public boolean isModuleEnabledFromStore(UUID tenantId, ModuleCode moduleCode) {
        return cacheService.getEntitlements(tenantId, () -> entitlementRepository.findByTenantId(tenantId))
                .stream()
                .filter(e -> e.getModuleCode() == moduleCode)
                .anyMatch(e -> {
                    Instant now = Instant.now();
                    ModuleAccessStatus status = e.getStatus();
                    return status.grantsAccessAt(now, e.getEndsAt(), e.getGraceUntil());
                });
    }

    public void invalidateCache(UUID tenantId) {
        cacheService.invalidateTenant(tenantId);
    }
}
