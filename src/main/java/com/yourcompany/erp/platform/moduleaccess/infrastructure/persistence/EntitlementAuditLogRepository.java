package com.yourcompany.erp.platform.moduleaccess.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface EntitlementAuditLogRepository extends JpaRepository<EntitlementAuditLogJpaEntity, UUID> {

    List<EntitlementAuditLogJpaEntity> findByTenantIdOrderByCreatedAtDesc(UUID tenantId);
}
