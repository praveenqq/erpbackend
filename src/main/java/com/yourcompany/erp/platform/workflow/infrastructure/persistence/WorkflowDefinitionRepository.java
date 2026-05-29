package com.yourcompany.erp.platform.workflow.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface WorkflowDefinitionRepository extends JpaRepository<WorkflowDefinitionJpaEntity, UUID> {

    Optional<WorkflowDefinitionJpaEntity> findByTenantIdAndCode(UUID tenantId, String code);
}
