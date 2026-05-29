package com.yourcompany.erp.modules.expenses.application;

import com.yourcompany.erp.platform.workflow.application.WorkflowApprovalService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class ExpenseWorkflowBridge {

    private final WorkflowApprovalService workflowApprovalService;

    public void startApprovalWorkflow(UUID tenantId, UUID expenseId) {
        workflowApprovalService.start(tenantId, WorkflowApprovalService.ENTITY_EXPENSE, expenseId);
    }

    public void approveWorkflow(UUID tenantId, UUID expenseId) {
        workflowApprovalService.approve(tenantId, WorkflowApprovalService.ENTITY_EXPENSE, expenseId);
    }

    public void rejectWorkflow(UUID tenantId, UUID expenseId) {
        workflowApprovalService.reject(tenantId, WorkflowApprovalService.ENTITY_EXPENSE, expenseId);
    }
}
