package com.yourcompany.erp.platform.subscriptions.domain.event;

import com.yourcompany.erp.sharedkernel.events.AbstractDomainEvent;

import java.util.UUID;

public class SubscriptionActivatedEvent extends AbstractDomainEvent {

    private final UUID subscriptionId;
    private final UUID tenantId;

    public SubscriptionActivatedEvent(UUID subscriptionId, UUID tenantId) {
        this.subscriptionId = subscriptionId;
        this.tenantId = tenantId;
    }

    @Override
    public String eventType() {
        return "subscription.activated";
    }

    public UUID subscriptionId() { return subscriptionId; }
    public UUID tenantId() { return tenantId; }
}
