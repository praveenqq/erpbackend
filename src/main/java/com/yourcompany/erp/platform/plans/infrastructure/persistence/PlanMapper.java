package com.yourcompany.erp.platform.plans.infrastructure.persistence;

import com.yourcompany.erp.platform.plans.domain.Plan;
import com.yourcompany.erp.platform.plans.domain.PlanStatus;
import com.yourcompany.erp.platform.plans.domain.PlanType;
import com.yourcompany.erp.platform.plans.domain.PlanVersion;
import com.yourcompany.erp.platform.plans.domain.PlanVisibility;
import org.springframework.stereotype.Component;

@Component
public class PlanMapper {

    public Plan toDomain(PlanJpaEntity entity) {
        return Plan.reconstitute(
                entity.getId(),
                entity.getCode(),
                entity.getName(),
                entity.getDescription(),
                PlanVisibility.valueOf(entity.getVisibility()),
                PlanStatus.valueOf(entity.getStatus()),
                PlanType.valueOf(entity.getPlanType()),
                entity.isPublic(),
                entity.isCustom(),
                entity.getTrialDays(),
                entity.getCurrentVersion(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }

    public void apply(Plan plan, PlanJpaEntity entity) {
        entity.setCode(plan.getCode());
        entity.setName(plan.getName());
        entity.setDescription(plan.getDescription());
        entity.setVisibility(plan.getVisibility().name());
        entity.setStatus(plan.getStatus().name());
        entity.setPlanType(plan.getPlanType().name());
        entity.setPublic(plan.isPublic());
        entity.setCustom(plan.isCustom());
        entity.setTrialDays(plan.getTrialDays());
        entity.setCurrentVersion(plan.getCurrentVersion());
        entity.setUpdatedAt(plan.getUpdatedAt());
    }

    public PlanJpaEntity toNewEntity(Plan plan) {
        PlanJpaEntity entity = new PlanJpaEntity();
        entity.setId(plan.getId());
        entity.setCreatedAt(plan.getCreatedAt());
        apply(plan, entity);
        return entity;
    }

    public PlanVersion toVersionDomain(PlanVersionJpaEntity entity) {
        return PlanVersion.reconstitute(
                entity.getId(),
                entity.getPlanId(),
                entity.getVersion(),
                entity.getCode(),
                entity.getName(),
                PlanStatus.valueOf(entity.getStatus()),
                entity.getEffectiveFrom(),
                entity.getEffectiveUntil(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }

    public PlanVersionJpaEntity toNewVersionEntity(PlanVersion version) {
        PlanVersionJpaEntity entity = new PlanVersionJpaEntity();
        entity.setId(version.getId());
        entity.setPlanId(version.getPlanId());
        entity.setVersion(version.getVersion());
        entity.setCode(version.getCode());
        entity.setName(version.getName());
        entity.setStatus(version.getStatus().name());
        entity.setEffectiveFrom(version.getEffectiveFrom());
        entity.setEffectiveUntil(version.getEffectiveUntil());
        entity.setActive(version.getStatus() == PlanStatus.ACTIVE);
        entity.setCreatedAt(version.getCreatedAt());
        entity.setUpdatedAt(version.getUpdatedAt());
        return entity;
    }

    public void applyVersion(PlanVersion version, PlanVersionJpaEntity entity) {
        entity.setStatus(version.getStatus().name());
        entity.setEffectiveFrom(version.getEffectiveFrom());
        entity.setEffectiveUntil(version.getEffectiveUntil());
        entity.setActive(version.getStatus() == PlanStatus.ACTIVE);
        entity.setUpdatedAt(version.getUpdatedAt());
    }
}
