package com.yourcompany.erp.modules.expenses.domain.event;

import com.yourcompany.erp.sharedkernel.events.AbstractDomainEvent;

import java.util.UUID;

public class ExpenseApprovedEvent extends AbstractDomainEvent {

    private final UUID expenseId;
    private final UUID tenantId;
    private final UUID approvedBy;

    public ExpenseApprovedEvent(UUID expenseId, UUID tenantId, UUID approvedBy) {
        this.expenseId = expenseId;
        this.tenantId = tenantId;
        this.approvedBy = approvedBy;
    }

    @Override
    public String eventType() {
        return "expense.approved";
    }

    public UUID expenseId() { return expenseId; }
    public UUID tenantId() { return tenantId; }
    public UUID approvedBy() { return approvedBy; }
}
