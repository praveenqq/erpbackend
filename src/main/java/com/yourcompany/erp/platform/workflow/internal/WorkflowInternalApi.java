package com.yourcompany.erp.platform.workflow.internal;

import com.yourcompany.erp.platform.workflow.infrastructure.persistence.WorkflowDefinitionJpaEntity;
import com.yourcompany.erp.platform.workflow.infrastructure.persistence.WorkflowDefinitionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class WorkflowInternalApi {

    private final WorkflowDefinitionRepository workflowDefinitionRepository;

    public void seedApprovalWorkflow(UUID tenantId, String moduleCode) {
        String code = moduleCode + "_APPROVAL";
        if (workflowDefinitionRepository.findByTenantIdAndCode(tenantId, code).isPresent()) {
            return;
        }
        WorkflowDefinitionJpaEntity definition = new WorkflowDefinitionJpaEntity();
        definition.setTenantId(tenantId);
        definition.setCode(code);
        definition.setName(moduleCode + " approval workflow");
        definition.setModuleCode(moduleCode);
        definition.setActive(true);
        workflowDefinitionRepository.save(definition);
    }
}
