package com.yourcompany.erp.platform.plans.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

public interface PlanAuditLogRepository extends JpaRepository<PlanAuditLogJpaEntity, java.util.UUID> {
}
