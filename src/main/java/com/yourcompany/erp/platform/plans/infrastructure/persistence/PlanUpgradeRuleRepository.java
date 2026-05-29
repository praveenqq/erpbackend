package com.yourcompany.erp.platform.plans.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface PlanUpgradeRuleRepository extends JpaRepository<PlanUpgradeRuleJpaEntity, UUID> {

    Optional<PlanUpgradeRuleJpaEntity> findByFromPlanIdAndToPlanId(UUID fromPlanId, UUID toPlanId);
}
