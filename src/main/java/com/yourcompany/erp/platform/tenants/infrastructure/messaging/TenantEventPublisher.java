package com.yourcompany.erp.platform.tenants.infrastructure.messaging;

import com.yourcompany.erp.platform.messaging.outbox.OutboxEventPublisher;
import com.yourcompany.erp.sharedkernel.events.DomainEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class TenantEventPublisher {

    private static final String AGGREGATE_TYPE = "TENANT";

    private final OutboxEventPublisher outboxEventPublisher;

    public void publish(DomainEvent event, UUID tenantId) {
        outboxEventPublisher.publish(tenantId, AGGREGATE_TYPE, tenantId, event);
    }
}
