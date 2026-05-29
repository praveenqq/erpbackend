package com.yourcompany.erp.modules.expenses.domain.event;

import com.yourcompany.erp.sharedkernel.events.AbstractDomainEvent;

import java.util.UUID;

public class ExpenseSubmittedEvent extends AbstractDomainEvent {

    private final UUID expenseId;
    private final UUID tenantId;

    public ExpenseSubmittedEvent(UUID expenseId, UUID tenantId) {
        this.expenseId = expenseId;
        this.tenantId = tenantId;
    }

    @Override
    public String eventType() {
        return "expense.submitted";
    }

    public UUID expenseId() { return expenseId; }
    public UUID tenantId() { return tenantId; }
}
