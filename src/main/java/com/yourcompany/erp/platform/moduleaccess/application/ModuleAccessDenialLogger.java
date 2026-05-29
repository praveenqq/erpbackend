package com.yourcompany.erp.platform.moduleaccess.application;

import com.yourcompany.erp.platform.moduleaccess.domain.FeatureCode;
import com.yourcompany.erp.platform.moduleaccess.domain.ModuleCode;
import com.yourcompany.erp.platform.moduleaccess.infrastructure.persistence.ModuleAccessDenialLogJpaEntity;
import com.yourcompany.erp.platform.moduleaccess.infrastructure.persistence.ModuleAccessDenialLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ModuleAccessDenialLogger {

    private final ModuleAccessDenialLogRepository denialLogRepository;

    @Transactional
    public void log(UUID tenantId, UUID userId, ModuleCode moduleCode, FeatureCode featureCode,
                    String endpoint, String denialReason, String subscriptionStatus,
                    String entitlementStatus) {
        ModuleAccessDenialLogJpaEntity log = new ModuleAccessDenialLogJpaEntity();
        log.setTenantId(tenantId);
        log.setUserId(userId);
        log.setModuleCode(moduleCode.name());
        if (featureCode != null) {
            log.setFeatureCode(featureCode.name());
        }
        log.setEndpoint(endpoint);
        log.setDenialReason(denialReason);
        log.setSubscriptionStatus(subscriptionStatus);
        log.setEntitlementStatus(entitlementStatus);
        denialLogRepository.save(log);
    }
}
