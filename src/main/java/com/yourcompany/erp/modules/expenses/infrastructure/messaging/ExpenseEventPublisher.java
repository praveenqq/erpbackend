package com.yourcompany.erp.modules.expenses.infrastructure.messaging;

import com.yourcompany.erp.platform.messaging.outbox.OutboxEventPublisher;
import com.yourcompany.erp.sharedkernel.events.DomainEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class ExpenseEventPublisher {

    private static final String AGGREGATE_TYPE = "EXPENSE";

    private final OutboxEventPublisher outboxEventPublisher;

    public void publish(DomainEvent event, UUID tenantId, UUID expenseId) {
        outboxEventPublisher.publish(tenantId, AGGREGATE_TYPE, expenseId, event);
    }
}
