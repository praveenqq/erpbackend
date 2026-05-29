package com.yourcompany.erp.platform.moduleaccess.application;

import com.yourcompany.erp.platform.moduleaccess.domain.ModuleAccessStatus;
import com.yourcompany.erp.platform.moduleaccess.infrastructure.persistence.TenantModuleEntitlementJpaEntity;
import com.yourcompany.erp.platform.moduleaccess.infrastructure.persistence.TenantModuleEntitlementRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class ModuleEntitlementExpiryJob {

    private final TenantModuleEntitlementRepository entitlementRepository;
    private final EntitlementAuditService auditService;
    private final EntitlementCacheService cacheService;

    @Scheduled(cron = "0 15 * * * *")
    @Transactional
    public void expireTrialsAndGrace() {
        Instant now = Instant.now();
        List<TenantModuleEntitlementJpaEntity> trials = entitlementRepository.findAll().stream()
                .filter(e -> e.getStatus() == ModuleAccessStatus.TRIAL || e.getStatus() == ModuleAccessStatus.GRACE_PERIOD)
                .toList();
        for (TenantModuleEntitlementJpaEntity ent : trials) {
            if (ent.getEndsAt() != null && now.isAfter(ent.getEndsAt())) {
                if (ent.getGraceUntil() != null && now.isBefore(ent.getGraceUntil())) {
                    if (ent.getStatus() != ModuleAccessStatus.GRACE_PERIOD) {
                        ent.setStatus(ModuleAccessStatus.GRACE_PERIOD);
                        entitlementRepository.save(ent);
                        auditService.recordModuleChange(ent.getTenantId(), ent.getModuleCode(),
                                "MODULE_GRACE_PERIOD", ModuleAccessStatus.TRIAL.name(),
                                ModuleAccessStatus.GRACE_PERIOD.name(), ent.getSource(), null, "Trial ended");
                        cacheService.invalidateTenant(ent.getTenantId());
                    }
                } else if (ent.getGraceUntil() == null || now.isAfter(ent.getGraceUntil())) {
                    ent.setStatus(ModuleAccessStatus.EXPIRED);
                    entitlementRepository.save(ent);
                    auditService.recordModuleChange(ent.getTenantId(), ent.getModuleCode(),
                            "MODULE_TRIAL_EXPIRED", ModuleAccessStatus.TRIAL.name(),
                            ModuleAccessStatus.EXPIRED.name(), ent.getSource(), null, "Trial/grace expired");
                    cacheService.invalidateTenant(ent.getTenantId());
                    log.info("Expired module {} for tenant {}", ent.getModuleCode(), ent.getTenantId());
                }
            }
        }
    }
}
