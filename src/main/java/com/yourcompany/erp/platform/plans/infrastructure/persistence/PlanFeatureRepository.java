package com.yourcompany.erp.platform.plans.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface PlanFeatureRepository extends JpaRepository<PlanFeatureJpaEntity, UUID> {

    List<PlanFeatureJpaEntity> findByPlanIdAndEnabledTrue(UUID planId);
}
