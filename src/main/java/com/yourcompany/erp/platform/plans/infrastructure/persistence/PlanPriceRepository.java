package com.yourcompany.erp.platform.plans.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface PlanPriceRepository extends JpaRepository<PlanPriceJpaEntity, UUID> {

    List<PlanPriceJpaEntity> findByPlanVersionId(UUID planVersionId);
}
