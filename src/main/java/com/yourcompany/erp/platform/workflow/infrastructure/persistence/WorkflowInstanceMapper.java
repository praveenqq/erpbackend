package com.yourcompany.erp.platform.workflow.infrastructure.persistence;

import com.yourcompany.erp.platform.workflow.domain.WorkflowInstance;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class WorkflowInstanceMapper {

    public WorkflowInstance toDomain(WorkflowInstanceJpaEntity entity) {
        WorkflowInstance instance = new WorkflowInstance(
                entity.getId(),
                entity.getTenantId(),
                entity.getEntityType(),
                entity.getEntityId());
        if (entity.getStatus() != null) {
            switch (entity.getStatus()) {
                case APPROVED -> instance.approve();
                case REJECTED -> instance.reject();
                default -> { }
            }
        }
        return instance;
    }

    public WorkflowInstanceJpaEntity toEntity(WorkflowInstance instance, UUID definitionId) {
        WorkflowInstanceJpaEntity entity = new WorkflowInstanceJpaEntity();
        entity.setId(instance.getId());
        entity.setTenantId(instance.getTenantId());
        entity.setDefinitionId(definitionId);
        entity.setEntityType(instance.getEntityType());
        entity.setEntityId(instance.getEntityId());
        entity.setStatus(instance.getStatus());
        entity.setCurrentStep(0);
        return entity;
    }

    public void applyDomain(WorkflowInstanceJpaEntity entity, WorkflowInstance instance) {
        entity.setStatus(instance.getStatus());
    }
}
