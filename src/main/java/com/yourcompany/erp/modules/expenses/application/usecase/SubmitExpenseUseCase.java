package com.yourcompany.erp.modules.expenses.application.usecase;

import com.yourcompany.erp.common.exception.ResourceNotFoundException;
import com.yourcompany.erp.modules.expenses.application.ExpenseWorkflowBridge;
import com.yourcompany.erp.modules.expenses.domain.ExpenseClaim;
import com.yourcompany.erp.modules.expenses.domain.event.ExpenseSubmittedEvent;
import com.yourcompany.erp.modules.expenses.infrastructure.messaging.ExpenseEventPublisher;
import com.yourcompany.erp.modules.expenses.infrastructure.persistence.ExpenseClaimMapper;
import com.yourcompany.erp.modules.expenses.infrastructure.persistence.ExpenseClaimRepository;
import com.yourcompany.erp.platform.moduleaccess.annotation.RequiresModule;
import com.yourcompany.erp.platform.moduleaccess.domain.ModuleCode;
import com.yourcompany.erp.tenancy.guard.TenantAccessGuard;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Component
@RequiredArgsConstructor
@RequiresModule(ModuleCode.EXPENSES)
public class SubmitExpenseUseCase {

    private final ExpenseClaimRepository expenseClaimRepository;
    private final ExpenseClaimMapper expenseClaimMapper;
    private final ExpenseEventPublisher eventPublisher;
    private final TenantAccessGuard tenantAccessGuard;
    private final ExpenseWorkflowBridge expenseWorkflowBridge;

    @Transactional
    public ExpenseClaim execute(UUID expenseId) {
        UUID tenantId = tenantAccessGuard.requireTenantId();
        ExpenseClaim claim = expenseClaimRepository.findByIdAndTenantId(expenseId, tenantId)
                .map(expenseClaimMapper::toDomain)
                .orElseThrow(() -> new ResourceNotFoundException("Expense", expenseId));
        claim.submit();
        expenseWorkflowBridge.startApprovalWorkflow(tenantId, expenseId);
        ExpenseClaim saved = expenseClaimMapper.toDomain(
                expenseClaimRepository.save(expenseClaimMapper.toEntity(claim)));
        eventPublisher.publish(new ExpenseSubmittedEvent(saved.getId(), saved.getTenantId()),
                saved.getTenantId(), saved.getId());
        return saved;
    }
}
