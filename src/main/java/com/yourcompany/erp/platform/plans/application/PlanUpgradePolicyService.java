package com.yourcompany.erp.platform.plans.application;

import com.yourcompany.erp.common.exception.DomainException;
import com.yourcompany.erp.platform.moduleaccess.application.TechnicalModuleRegistry;
import com.yourcompany.erp.platform.moduleaccess.domain.ModuleCode;
import com.yourcompany.erp.platform.plans.domain.PlanStatus;
import com.yourcompany.erp.platform.plans.infrastructure.persistence.PlanUpgradeRuleJpaEntity;
import com.yourcompany.erp.platform.plans.infrastructure.persistence.PlanUpgradeRuleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PlanUpgradePolicyService {

    private final PlanUpgradeRuleRepository upgradeRuleRepository;
    private final TechnicalModuleRegistry moduleRegistry;

    public void assertUpgradeAllowed(UUID fromPlanId, UUID toPlanId) {
        if (fromPlanId.equals(toPlanId)) {
            throw DomainException.of("Target plan must differ from current plan");
        }
        upgradeRuleRepository.findByFromPlanIdAndToPlanId(fromPlanId, toPlanId)
                .filter(PlanUpgradeRuleJpaEntity::isAllowed)
                .orElseThrow(() -> DomainException.of("Plan upgrade path not allowed"));
    }

    public boolean isUpgradeAllowed(UUID fromPlanId, UUID toPlanId) {
        if (fromPlanId.equals(toPlanId)) {
            return false;
        }
        return upgradeRuleRepository.findByFromPlanIdAndToPlanId(fromPlanId, toPlanId)
                .map(PlanUpgradeRuleJpaEntity::isAllowed)
                .orElse(true);
    }

    public void validateModuleDependencies(List<ModuleCode> modules) {
        Set<ModuleCode> enabled = new HashSet<>(modules);
        for (ModuleCode module : modules) {
            moduleRegistry.find(module).ifPresent(def -> {
                for (ModuleCode dep : def.dependsOnModules()) {
                    if (!enabled.contains(dep)) {
                        throw DomainException.of("Module %s requires %s".formatted(module, dep));
                    }
                }
            });
        }
    }

    public void assertVersionEditable(PlanStatus versionStatus) {
        if (versionStatus != PlanStatus.DRAFT) {
            throw DomainException.of("Active plan versions cannot be edited; create a new version");
        }
    }
}
