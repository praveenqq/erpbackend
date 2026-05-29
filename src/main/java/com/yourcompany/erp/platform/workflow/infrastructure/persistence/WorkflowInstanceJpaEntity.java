package com.yourcompany.erp.platform.workflow.infrastructure.persistence;

import com.yourcompany.erp.platform.workflow.domain.ApprovalStatus;
import com.yourcompany.erp.sharedkernel.entity.TenantScopedEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Entity
@Table(name = "workflow_instances")
@Getter
@Setter
public class WorkflowInstanceJpaEntity extends TenantScopedEntity {

    @Column(name = "definition_id", nullable = false)
    private UUID definitionId;

    @Column(name = "entity_type", nullable = false)
    private String entityType;

    @Column(name = "entity_id", nullable = false)
    private UUID entityId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ApprovalStatus status;

    @Column(name = "current_step", nullable = false)
    private int currentStep;
}
