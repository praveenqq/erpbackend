package com.yourcompany.erp.platform.subscriptions.application;

import com.yourcompany.erp.platform.subscriptions.infrastructure.persistence.SubscriptionEventJpaEntity;
import com.yourcompany.erp.platform.subscriptions.infrastructure.persistence.SubscriptionEventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class SubscriptionEventRecorder {

    private final SubscriptionEventRepository subscriptionEventRepository;

    public void record(UUID subscriptionId, UUID tenantId, String eventType,
                       UUID actorUserId, String oldValue, String newValue, String reason) {
        SubscriptionEventJpaEntity event = new SubscriptionEventJpaEntity();
        event.setSubscriptionId(subscriptionId);
        event.setTenantId(tenantId);
        event.setEventType(eventType);
        event.setActorUserId(actorUserId);
        event.setOldValue(oldValue);
        event.setNewValue(newValue);
        event.setReason(reason);
        subscriptionEventRepository.save(event);
    }
}
