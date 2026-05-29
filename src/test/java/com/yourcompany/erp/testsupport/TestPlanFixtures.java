package com.yourcompany.erp.testsupport;

import com.yourcompany.erp.platform.moduleaccess.domain.ModuleCode;
import com.yourcompany.erp.platform.plans.infrastructure.persistence.PlanJpaEntity;
import com.yourcompany.erp.platform.plans.infrastructure.persistence.PlanModuleEntitlementJpaEntity;
import com.yourcompany.erp.platform.plans.infrastructure.persistence.PlanModuleEntitlementRepository;
import com.yourcompany.erp.platform.plans.infrastructure.persistence.PlanRepository;
import com.yourcompany.erp.platform.plans.infrastructure.persistence.PlanVersionJpaEntity;
import com.yourcompany.erp.platform.plans.infrastructure.persistence.PlanVersionRepository;

import java.math.BigDecimal;
import java.util.List;

public final class TestPlanFixtures {

    private TestPlanFixtures() {
    }

    public static PlanJpaEntity ensureStandardPlan(PlanRepository planRepository,
                                                   PlanVersionRepository planVersionRepository,
                                                   PlanModuleEntitlementRepository moduleEntitlementRepository) {
        PlanJpaEntity plan = planRepository.findByCode("STANDARD").orElseGet(() -> {
            PlanJpaEntity created = new PlanJpaEntity();
            created.setCode("STANDARD");
            created.setName("Standard");
            created.setBillingCycle("MONTHLY");
            created.setPriceAmount(BigDecimal.valueOf(4999));
            created.setCurrency("INR");
            created.setStatus("ACTIVE");
            created.setCurrentVersion(1);
            return planRepository.save(created);
        });

        PlanVersionJpaEntity version = planVersionRepository
                .findFirstByPlanIdAndStatusOrderByVersionDesc(plan.getId(), "ACTIVE")
                .orElseGet(() -> planVersionRepository.findByPlanIdAndVersion(plan.getId(), 1)
                        .orElseGet(() -> {
                            PlanVersionJpaEntity created = new PlanVersionJpaEntity();
                            created.setPlanId(plan.getId());
                            created.setVersion(1);
                            created.setCode(plan.getCode());
                            created.setName(plan.getName());
                            created.setBillingCycle(plan.getBillingCycle());
                            created.setPriceAmount(plan.getPriceAmount());
                            created.setCurrency(plan.getCurrency());
                            created.setStatus("ACTIVE");
                            created.setActive(true);
                            return planVersionRepository.save(created);
                        }));

        for (ModuleCode module : List.of(ModuleCode.EXPENSES, ModuleCode.LEAVE, ModuleCode.ATTENDANCE)) {
            boolean exists = moduleEntitlementRepository
                    .findByPlanVersionIdAndIsIncludedTrue(version.getId()).stream()
                    .anyMatch(e -> module.name().equals(e.getModuleCode()));
            if (!exists) {
                PlanModuleEntitlementJpaEntity entitlement = new PlanModuleEntitlementJpaEntity();
                entitlement.setPlanVersionId(version.getId());
                entitlement.setModuleCode(module.name());
                entitlement.setStatus("INCLUDED");
                entitlement.setIncluded(true);
                moduleEntitlementRepository.save(entitlement);
            }
        }
        return plan;
    }
}
