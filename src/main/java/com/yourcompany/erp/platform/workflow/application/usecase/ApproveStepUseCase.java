package com.yourcompany.erp.platform.workflow.application.usecase;

import com.yourcompany.erp.common.exception.ResourceNotFoundException;
import com.yourcompany.erp.platform.workflow.domain.WorkflowInstance;
import com.yourcompany.erp.platform.workflow.infrastructure.persistence.WorkflowInstanceMapper;
import com.yourcompany.erp.platform.workflow.infrastructure.persistence.WorkflowInstanceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class ApproveStepUseCase {

    private final WorkflowInstanceRepository workflowInstanceRepository;
    private final WorkflowInstanceMapper workflowInstanceMapper;

    @Transactional
    public WorkflowInstance execute(UUID tenantId, String entityType, UUID entityId) {
        var entity = workflowInstanceRepository
                .findByTenantIdAndEntityTypeAndEntityId(tenantId, entityType, entityId)
                .orElseThrow(() -> new ResourceNotFoundException("WorkflowInstance", entityId));
        WorkflowInstance instance = workflowInstanceMapper.toDomain(entity);
        instance.approve();
        workflowInstanceMapper.applyDomain(entity, instance);
        return workflowInstanceMapper.toDomain(workflowInstanceRepository.save(entity));
    }
}
