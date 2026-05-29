package com.yourcompany.erp.platform.plans.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface PlanModuleEntitlementRepository extends JpaRepository<PlanModuleEntitlementJpaEntity, UUID> {

    List<PlanModuleEntitlementJpaEntity> findByPlanVersionIdAndIsIncludedTrue(UUID planVersionId);

    void deleteByPlanVersionId(UUID planVersionId);
}
