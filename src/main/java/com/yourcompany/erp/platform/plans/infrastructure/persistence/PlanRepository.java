package com.yourcompany.erp.platform.plans.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PlanRepository extends JpaRepository<PlanJpaEntity, UUID> {

    Optional<PlanJpaEntity> findByCode(String code);

    List<PlanJpaEntity> findByIsPublicTrueAndStatus(String status);

    List<PlanJpaEntity> findByStatus(String status);
}
