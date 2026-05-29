package com.yourcompany.erp.platform.plans.infrastructure.persistence;

import com.yourcompany.erp.common.exception.ResourceNotFoundException;
import com.yourcompany.erp.platform.plans.domain.Plan;
import com.yourcompany.erp.platform.plans.domain.PlanVersion;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class PlanPersistence {

    private final PlanRepository planRepository;
    private final PlanVersionRepository planVersionRepository;
    private final PlanMapper planMapper;

    public Plan save(Plan plan) {
        PlanJpaEntity entity = planRepository.findById(plan.getId())
                .map(existing -> {
                    planMapper.apply(plan, existing);
                    return existing;
                })
                .orElseGet(() -> planMapper.toNewEntity(plan));
        return planMapper.toDomain(planRepository.save(entity));
    }

    public PlanVersion saveVersion(PlanVersion version) {
        PlanVersionJpaEntity entity = planVersionRepository.findById(version.getId())
                .map(existing -> {
                    planMapper.applyVersion(version, existing);
                    return existing;
                })
                .orElseGet(() -> planMapper.toNewVersionEntity(version));
        return planMapper.toVersionDomain(planVersionRepository.save(entity));
    }

    public Plan requirePlan(UUID planId) {
        return planRepository.findById(planId)
                .map(planMapper::toDomain)
                .orElseThrow(() -> new ResourceNotFoundException("Plan", planId));
    }

    public Plan requirePlanByCode(String code) {
        return planRepository.findByCode(code)
                .map(planMapper::toDomain)
                .orElseThrow(() -> new ResourceNotFoundException("Plan", code));
    }

    public PlanVersion requireVersion(UUID planVersionId) {
        return planVersionRepository.findById(planVersionId)
                .map(planMapper::toVersionDomain)
                .orElseThrow(() -> new ResourceNotFoundException("PlanVersion", planVersionId));
    }
}
