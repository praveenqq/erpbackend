package com.yourcompany.erp.modules.expenses.infrastructure.persistence;

import com.yourcompany.erp.modules.expenses.domain.ExpenseClaim;
import com.yourcompany.erp.modules.expenses.domain.ExpenseLineItem;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ExpenseClaimMapper {

    public ExpenseClaim toDomain(ExpenseClaimJpaEntity entity) {
        ExpenseClaim claim = ExpenseClaim.reconstitute(
                entity.getId(),
                entity.getTenantId(),
                entity.getCompanyId(),
                entity.getEmployeeId(),
                entity.getTitle(),
                entity.getCurrency(),
                entity.getTotalAmount(),
                entity.getStatus(),
                entity.getSubmittedAt());
        if (entity.getLineItems() != null) {
            entity.getLineItems().forEach(item -> claim.addLineItem(new ExpenseLineItem(
                    item.getId(),
                    item.getCategory(),
                    item.getDescription(),
                    item.getAmount(),
                    item.getExpenseDate())));
        }
        return claim;
    }

    public ExpenseClaimJpaEntity toEntity(ExpenseClaim claim) {
        ExpenseClaimJpaEntity entity = new ExpenseClaimJpaEntity();
        entity.setId(claim.getId());
        entity.setTenantId(claim.getTenantId());
        entity.setCompanyId(claim.getCompanyId());
        entity.setEmployeeId(claim.getEmployeeId());
        entity.setTitle(claim.getTitle());
        entity.setCurrency(claim.getCurrency());
        entity.setTotalAmount(claim.getTotalAmount());
        entity.setStatus(claim.getStatus());
        entity.setSubmittedAt(claim.getSubmittedAt());
        entity.getLineItems().clear();
        claim.getLineItems().forEach(item -> entity.getLineItems().add(toLineItemEntity(entity, item)));
        return entity;
    }

    private ExpenseLineItemJpaEntity toLineItemEntity(ExpenseClaimJpaEntity claim, ExpenseLineItem item) {
        ExpenseLineItemJpaEntity entity = new ExpenseLineItemJpaEntity();
        entity.setId(item.id());
        entity.setExpenseClaim(claim);
        entity.setCategory(item.category());
        entity.setDescription(item.description());
        entity.setAmount(item.amount());
        entity.setExpenseDate(item.expenseDate());
        return entity;
    }
}
