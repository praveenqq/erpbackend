package com.yourcompany.erp.platform.moduleaccess.application;

import com.yourcompany.erp.platform.moduleaccess.domain.FeatureCode;
import com.yourcompany.erp.platform.moduleaccess.domain.ModuleCode;
import com.yourcompany.erp.platform.moduleaccess.infrastructure.persistence.TenantFeatureEntitlementJpaEntity;
import com.yourcompany.erp.platform.moduleaccess.infrastructure.persistence.TenantFeatureEntitlementRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class FeatureEntitlementService {

    private final TenantFeatureEntitlementRepository featureEntitlementRepository;
    private final EntitlementAuditService auditService;
    private final EntitlementCacheService cacheService;

    @Transactional
    public void enableFeature(UUID tenantId, ModuleCode moduleCode, FeatureCode featureCode,
                              UUID actorId, String reason) {
        TenantFeatureEntitlementJpaEntity ent = featureEntitlementRepository
                .findByTenantIdAndModuleCodeAndFeatureCode(tenantId, moduleCode.name(), featureCode.name())
                .orElseGet(() -> {
                    TenantFeatureEntitlementJpaEntity created = new TenantFeatureEntitlementJpaEntity();
                    created.setTenantId(tenantId);
                    created.setModuleCode(moduleCode.name());
                    created.setFeatureCode(featureCode.name());
                    return created;
                });
        String oldStatus = ent.getStatus();
        ent.setStatus("ENABLED");
        ent.setStartsAt(Instant.now());
        featureEntitlementRepository.save(ent);
        auditService.recordFeatureChange(tenantId, moduleCode, featureCode, "FEATURE_ENABLED",
                oldStatus, "ENABLED", actorId, reason);
        cacheService.invalidateTenant(tenantId);
    }

    @Transactional(readOnly = true)
    public List<TenantFeatureEntitlementJpaEntity> listForTenant(UUID tenantId) {
        return featureEntitlementRepository.findByTenantId(tenantId);
    }

    @Transactional(readOnly = true)
    public boolean isFeatureEnabled(UUID tenantId, ModuleCode moduleCode, FeatureCode featureCode) {
        return featureEntitlementRepository
                .findByTenantIdAndModuleCodeAndFeatureCode(tenantId, moduleCode.name(), featureCode.name())
                .map(f -> "ENABLED".equals(f.getStatus()))
                .orElse(true);
    }
}
