package com.yourcompany.erp.platform.plans.application;

import com.yourcompany.erp.common.exception.ResourceNotFoundException;
import com.yourcompany.erp.platform.plans.domain.PlanStatus;
import com.yourcompany.erp.platform.plans.infrastructure.persistence.PlanJpaEntity;
import com.yourcompany.erp.platform.plans.infrastructure.persistence.PlanLimitRepository;
import com.yourcompany.erp.platform.plans.infrastructure.persistence.PlanModuleEntitlementRepository;
import com.yourcompany.erp.platform.plans.infrastructure.persistence.PlanPriceRepository;
import com.yourcompany.erp.platform.plans.infrastructure.persistence.PlanRepository;
import com.yourcompany.erp.platform.plans.infrastructure.persistence.PlanVersionRepository;
import com.yourcompany.erp.platform.plans.internal.PlanInternalApi;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PlanQueryService {

    private final PlanRepository planRepository;
    private final PlanVersionRepository planVersionRepository;
    private final PlanPriceRepository planPriceRepository;
    private final PlanModuleEntitlementRepository moduleEntitlementRepository;
    private final PlanLimitRepository planLimitRepository;
    private final PlanInternalApi planInternalApi;

    public List<PlanJpaEntity> listPublicPlans() {
        return planRepository.findByIsPublicTrueAndStatus(PlanStatus.ACTIVE.name());
    }

    public List<PlanJpaEntity> listInternalPlans() {
        return planRepository.findByStatus(PlanStatus.ACTIVE.name()).stream()
                .filter(p -> !p.isPublic())
                .toList();
    }

    public PlanJpaEntity getPublicByCode(String code) {
        PlanJpaEntity plan = planRepository.findByCode(code)
                .orElseThrow(() -> new ResourceNotFoundException("Plan", code));
        if (!plan.isPublic() || !PlanStatus.ACTIVE.name().equals(plan.getStatus())) {
            throw new ResourceNotFoundException("Plan", code);
        }
        return plan;
    }

    public PlanComparisonResult compare(List<String> planCodes) {
        List<PlanComparisonEntry> entries = new ArrayList<>();
        for (String code : planCodes) {
            PlanJpaEntity plan = getPublicByCode(code);
            PlanSnapshot snapshot = planInternalApi.getActivePlanVersion(code);
            entries.add(new PlanComparisonEntry(plan, snapshot));
        }
        entries.sort(Comparator.comparing(e -> e.plan().getCode()));
        return new PlanComparisonResult(entries);
    }

    public PlanDetailView getDetail(UUID planId) {
        PlanJpaEntity plan = planRepository.findById(planId)
                .orElseThrow(() -> new ResourceNotFoundException("Plan", planId));
        var versions = planVersionRepository.findByPlanIdOrderByVersionDesc(planId);
        return new PlanDetailView(plan, versions,
                versions.isEmpty() ? List.of() : planPriceRepository.findByPlanVersionId(versions.get(0).getId()),
                versions.isEmpty() ? List.of()
                        : moduleEntitlementRepository.findByPlanVersionIdAndIsIncludedTrue(versions.get(0).getId()),
                versions.isEmpty() ? List.of() : planLimitRepository.findByPlanVersionId(versions.get(0).getId()));
    }

    public record PlanComparisonEntry(PlanJpaEntity plan, PlanSnapshot snapshot) {
    }

    public record PlanComparisonResult(List<PlanComparisonEntry> plans) {
    }

    public record PlanDetailView(
            PlanJpaEntity plan,
            List<com.yourcompany.erp.platform.plans.infrastructure.persistence.PlanVersionJpaEntity> versions,
            List<com.yourcompany.erp.platform.plans.infrastructure.persistence.PlanPriceJpaEntity> prices,
            List<com.yourcompany.erp.platform.plans.infrastructure.persistence.PlanModuleEntitlementJpaEntity> modules,
            List<com.yourcompany.erp.platform.plans.infrastructure.persistence.PlanLimitJpaEntity> limits) {
    }
}
