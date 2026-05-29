package com.yourcompany.erp.platform.subscriptions.application;

import com.yourcompany.erp.platform.subscriptions.domain.event.SubscriptionLifecycleEvent;
import com.yourcompany.erp.platform.subscriptions.infrastructure.messaging.SubscriptionEventPublisher;
import com.yourcompany.erp.sharedkernel.events.DomainEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class SubscriptionLifecycleNotifier {

    private final SubscriptionEventRecorder eventRecorder;
    private final SubscriptionEventPublisher eventPublisher;

    public void notify(UUID subscriptionId, UUID tenantId, String auditEventType, UUID actorId,
                       String oldValue, String newValue, String reason, DomainEvent outboxEvent) {
        eventRecorder.record(subscriptionId, tenantId, auditEventType, actorId, oldValue, newValue, reason);
        if (outboxEvent != null) {
            eventPublisher.publish(outboxEvent, tenantId, subscriptionId);
        }
    }

    public void notifyLifecycle(UUID subscriptionId, UUID tenantId, String auditEventType, UUID actorId,
                                String oldValue, String newValue, String reason,
                                SubscriptionLifecycleEvent lifecycleEvent) {
        notify(subscriptionId, tenantId, auditEventType, actorId, oldValue, newValue, reason, lifecycleEvent);
    }
}
