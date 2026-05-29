package com.yourcompany.erp.platform.workflow.application;

import com.yourcompany.erp.platform.workflow.application.usecase.ApproveStepUseCase;
import com.yourcompany.erp.platform.workflow.application.usecase.RejectStepUseCase;
import com.yourcompany.erp.platform.workflow.application.usecase.StartWorkflowUseCase;
import com.yourcompany.erp.platform.workflow.domain.WorkflowInstance;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class WorkflowApprovalService {

    public static final String ENTITY_EXPENSE = "EXPENSE";

    private final StartWorkflowUseCase startWorkflowUseCase;
    private final ApproveStepUseCase approveStepUseCase;
    private final RejectStepUseCase rejectStepUseCase;

    public WorkflowInstance start(UUID tenantId, String entityType, UUID entityId) {
        return startWorkflowUseCase.execute(tenantId, entityType, entityId);
    }

    public WorkflowInstance approve(UUID tenantId, String entityType, UUID entityId) {
        return approveStepUseCase.execute(tenantId, entityType, entityId);
    }

    public WorkflowInstance reject(UUID tenantId, String entityType, UUID entityId) {
        return rejectStepUseCase.execute(tenantId, entityType, entityId);
    }
}
