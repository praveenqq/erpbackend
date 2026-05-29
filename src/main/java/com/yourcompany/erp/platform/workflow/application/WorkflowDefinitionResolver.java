package com.yourcompany.erp.platform.workflow.application;

import com.yourcompany.erp.platform.workflow.infrastructure.persistence.WorkflowDefinitionJpaEntity;
import com.yourcompany.erp.platform.workflow.infrastructure.persistence.WorkflowDefinitionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class WorkflowDefinitionResolver {

    private final WorkflowDefinitionRepository workflowDefinitionRepository;

    @Transactional
    public UUID resolveForModule(UUID tenantId, String moduleCode) {
        String code = moduleCode + "_APPROVAL";
        return workflowDefinitionRepository.findByTenantIdAndCode(tenantId, code)
                .map(WorkflowDefinitionJpaEntity::getId)
                .orElseGet(() -> {
                    WorkflowDefinitionJpaEntity definition = new WorkflowDefinitionJpaEntity();
                    definition.setTenantId(tenantId);
                    definition.setCode(code);
                    definition.setName(moduleCode + " approval workflow");
                    definition.setModuleCode(moduleCode);
                    definition.setActive(true);
                    return workflowDefinitionRepository.save(definition).getId();
                });
    }
}
