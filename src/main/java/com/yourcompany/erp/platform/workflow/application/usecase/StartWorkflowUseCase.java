package com.yourcompany.erp.platform.workflow.application.usecase;

import com.yourcompany.erp.common.exception.BusinessException;
import com.yourcompany.erp.platform.workflow.application.WorkflowDefinitionResolver;
import com.yourcompany.erp.platform.workflow.domain.WorkflowInstance;
import com.yourcompany.erp.platform.workflow.infrastructure.persistence.WorkflowInstanceJpaEntity;
import com.yourcompany.erp.platform.workflow.infrastructure.persistence.WorkflowInstanceMapper;
import com.yourcompany.erp.platform.workflow.infrastructure.persistence.WorkflowInstanceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class StartWorkflowUseCase {

    private final WorkflowInstanceRepository workflowInstanceRepository;
    private final WorkflowInstanceMapper workflowInstanceMapper;
    private final WorkflowDefinitionResolver workflowDefinitionResolver;

    @Transactional
    public WorkflowInstance execute(UUID tenantId, String entityType, UUID entityId) {
        if (workflowInstanceRepository.findByTenantIdAndEntityTypeAndEntityId(tenantId, entityType, entityId)
                .isPresent()) {
            throw new BusinessException("WORKFLOW_EXISTS", "Workflow already started for this entity");
        }
        UUID definitionId = workflowDefinitionResolver.resolveForModule(tenantId, entityType);
        WorkflowInstance instance = new WorkflowInstance(UUID.randomUUID(), tenantId, entityType, entityId);
        WorkflowInstanceJpaEntity saved = workflowInstanceRepository.save(
                workflowInstanceMapper.toEntity(instance, definitionId));
        return workflowInstanceMapper.toDomain(saved);
    }
}
