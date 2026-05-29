package com.yourcompany.erp.platform.notifications.application;

import com.yourcompany.erp.integrations.email.EmailIntegrationAdapter;
import com.yourcompany.erp.modules.expenses.domain.event.ExpenseApprovedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class ExpenseApprovedNotificationHandler {

    private final EmailIntegrationAdapter emailIntegrationAdapter;

    @EventListener
    public void onExpenseApproved(ExpenseApprovedEvent event) {
        log.info("Expense approved notification queued for expense {}", event.expenseId());
        emailIntegrationAdapter.send(
                "approver@tenant.local",
                "Expense approved",
                "Expense " + event.expenseId() + " was approved.");
    }
}
