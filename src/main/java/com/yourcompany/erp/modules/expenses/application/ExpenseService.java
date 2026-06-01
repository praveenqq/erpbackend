package com.yourcompany.erp.modules.expenses.application;

import com.yourcompany.erp.modules.expenses.domain.ExpenseClaim;
import com.yourcompany.erp.modules.expenses.domain.ExpenseLineItem;
import com.yourcompany.erp.modules.expenses.infrastructure.persistence.ExpenseClaimMapper;
import com.yourcompany.erp.modules.expenses.infrastructure.persistence.ExpenseClaimRepository;
import com.yourcompany.erp.platform.moduleaccess.annotation.RequiresModule;
import com.yourcompany.erp.platform.moduleaccess.domain.ModuleCode;
import com.yourcompany.erp.platform.subscriptions.internal.SubscriptionInternalApi;
import com.yourcompany.erp.tenancy.guard.TenantAccessGuard;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@RequiresModule(ModuleCode.EXPENSES)
public class ExpenseService {

    private final ExpenseClaimRepository expenseClaimRepository;
    private final ExpenseClaimMapper expenseClaimMapper;
    private final TenantAccessGuard tenantAccessGuard;
    private final SubscriptionInternalApi subscriptionInternalApi;

    @Transactional
    public ExpenseClaim create(UUID companyId, UUID employeeId, String title, String currency,
                               List<ExpenseLineItem> lineItems) {
        UUID tenantId = tenantAccessGuard.requireTenantId();
        subscriptionInternalApi.beforeExpenseCreated(tenantId);
        ExpenseClaim claim = new ExpenseClaim(UUID.randomUUID(), tenantId, companyId, employeeId, title, currency);
        lineItems.forEach(claim::addLineItem);
        ExpenseClaim saved = expenseClaimMapper.toDomain(expenseClaimRepository.save(expenseClaimMapper.toEntity(claim)));
        subscriptionInternalApi.afterExpenseCreated(tenantId);
        return saved;
    }

    @Transactional(readOnly = true)
    public ExpenseClaim getById(UUID id) {
        UUID tenantId = tenantAccessGuard.requireTenantId();
        return expenseClaimRepository.findByIdAndTenantId(id, tenantId)
                .map(expenseClaimMapper::toDomain)
                .orElseThrow(() -> new com.yourcompany.erp.common.exception.ResourceNotFoundException("Expense", id));
    }

    @Transactional(readOnly = true)
    public List<ExpenseClaim> listForTenant() {
        UUID tenantId = tenantAccessGuard.requireTenantId();
        return expenseClaimRepository.findByTenantIdOrderByCreatedAtDesc(tenantId)
                .stream().map(expenseClaimMapper::toDomain).toList();
    }
}
