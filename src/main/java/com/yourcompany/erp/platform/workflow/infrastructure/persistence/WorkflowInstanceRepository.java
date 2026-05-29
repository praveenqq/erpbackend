package com.yourcompany.erp.platform.workflow.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface WorkflowInstanceRepository extends JpaRepository<WorkflowInstanceJpaEntity, UUID> {

    Optional<WorkflowInstanceJpaEntity> findByTenantIdAndEntityTypeAndEntityId(
            UUID tenantId, String entityType, UUID entityId);
}
