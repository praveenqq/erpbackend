package com.yourcompany.erp.platform.subscriptions.infrastructure.messaging;

import com.yourcompany.erp.platform.messaging.outbox.OutboxEventPublisher;
import com.yourcompany.erp.sharedkernel.events.DomainEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class SubscriptionEventPublisher {

    private static final String AGGREGATE_TYPE = "SUBSCRIPTION";

    private final OutboxEventPublisher outboxEventPublisher;

    public void publish(DomainEvent event, UUID tenantId, UUID subscriptionId) {
        outboxEventPublisher.publish(tenantId, AGGREGATE_TYPE, subscriptionId, event);
    }
}
