package com.yourcompany.erp.modules.expenses.internal;

import com.yourcompany.erp.modules.expenses.domain.ExpenseClaim;
import com.yourcompany.erp.modules.expenses.infrastructure.persistence.ExpenseClaimMapper;
import com.yourcompany.erp.modules.expenses.infrastructure.persistence.ExpenseClaimRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class ExpenseInternalApi {

    private final ExpenseClaimRepository expenseClaimRepository;
    private final ExpenseClaimMapper expenseClaimMapper;

    public Optional<ExpenseClaim> findById(UUID tenantId, UUID expenseId) {
        return expenseClaimRepository.findByIdAndTenantId(expenseId, tenantId)
                .map(expenseClaimMapper::toDomain);
    }
}
