package com.yourcompany.erp.platform.plans.infrastructure.messaging;

import com.yourcompany.erp.platform.messaging.outbox.OutboxEventPublisher;
import com.yourcompany.erp.sharedkernel.events.DomainEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class PlanEventPublisher {

    private static final String AGGREGATE_TYPE = "PLAN";
    private static final UUID PLATFORM_TENANT = UUID.fromString("00000000-0000-0000-0000-000000000001");

    private final OutboxEventPublisher outboxEventPublisher;

    public void publish(DomainEvent event, UUID planId) {
        outboxEventPublisher.publish(PLATFORM_TENANT, AGGREGATE_TYPE, planId, event);
    }
}
