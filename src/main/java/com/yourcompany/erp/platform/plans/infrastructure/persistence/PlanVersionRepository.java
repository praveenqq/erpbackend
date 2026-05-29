package com.yourcompany.erp.platform.plans.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PlanVersionRepository extends JpaRepository<PlanVersionJpaEntity, UUID> {

    Optional<PlanVersionJpaEntity> findByPlanIdAndVersion(UUID planId, int version);

    List<PlanVersionJpaEntity> findByPlanIdOrderByVersionDesc(UUID planId);

    Optional<PlanVersionJpaEntity> findFirstByPlanIdAndStatusOrderByVersionDesc(UUID planId, String status);
}
