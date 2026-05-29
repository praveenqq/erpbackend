package com.yourcompany.erp.platform.subscriptions.domain.event;

import com.yourcompany.erp.sharedkernel.events.AbstractDomainEvent;

import java.util.UUID;

public class SubscriptionLifecycleEvent extends AbstractDomainEvent {

    private final String type;
    private final UUID subscriptionId;
    private final UUID tenantId;

    public SubscriptionLifecycleEvent(String type, UUID subscriptionId, UUID tenantId) {
        this.type = type;
        this.subscriptionId = subscriptionId;
        this.tenantId = tenantId;
    }

    @Override
    public String eventType() {
        return type;
    }

    public UUID subscriptionId() {
        return subscriptionId;
    }

    public UUID tenantId() {
        return tenantId;
    }

    public static SubscriptionLifecycleEvent created(UUID subscriptionId, UUID tenantId) {
        return new SubscriptionLifecycleEvent("subscription.created", subscriptionId, tenantId);
    }

    public static SubscriptionLifecycleEvent trialStarted(UUID subscriptionId, UUID tenantId) {
        return new SubscriptionLifecycleEvent("subscription.trial_started", subscriptionId, tenantId);
    }

    public static SubscriptionLifecycleEvent renewed(UUID subscriptionId, UUID tenantId) {
        return new SubscriptionLifecycleEvent("subscription.renewed", subscriptionId, tenantId);
    }

    public static SubscriptionLifecycleEvent pastDue(UUID subscriptionId, UUID tenantId) {
        return new SubscriptionLifecycleEvent("subscription.past_due", subscriptionId, tenantId);
    }

    public static SubscriptionLifecycleEvent gracePeriodStarted(UUID subscriptionId, UUID tenantId) {
        return new SubscriptionLifecycleEvent("subscription.grace_period_started", subscriptionId, tenantId);
    }

    public static SubscriptionLifecycleEvent suspended(UUID subscriptionId, UUID tenantId) {
        return new SubscriptionLifecycleEvent("subscription.suspended", subscriptionId, tenantId);
    }

    public static SubscriptionLifecycleEvent resumed(UUID subscriptionId, UUID tenantId) {
        return new SubscriptionLifecycleEvent("subscription.resumed", subscriptionId, tenantId);
    }

    public static SubscriptionLifecycleEvent cancelled(UUID subscriptionId, UUID tenantId) {
        return new SubscriptionLifecycleEvent("subscription.cancelled", subscriptionId, tenantId);
    }

    public static SubscriptionLifecycleEvent expired(UUID subscriptionId, UUID tenantId) {
        return new SubscriptionLifecycleEvent("subscription.expired", subscriptionId, tenantId);
    }

    public static SubscriptionLifecycleEvent planChanged(UUID subscriptionId, UUID tenantId) {
        return new SubscriptionLifecycleEvent("subscription.plan_changed", subscriptionId, tenantId);
    }

    public static SubscriptionLifecycleEvent addonAdded(UUID subscriptionId, UUID tenantId) {
        return new SubscriptionLifecycleEvent("subscription.addon_added", subscriptionId, tenantId);
    }

    public static SubscriptionLifecycleEvent addonRemoved(UUID subscriptionId, UUID tenantId) {
        return new SubscriptionLifecycleEvent("subscription.addon_removed", subscriptionId, tenantId);
    }

    public static SubscriptionLifecycleEvent paymentFailed(UUID subscriptionId, UUID tenantId) {
        return new SubscriptionLifecycleEvent("subscription.payment_failed", subscriptionId, tenantId);
    }

    public static SubscriptionLifecycleEvent paymentRecovered(UUID subscriptionId, UUID tenantId) {
        return new SubscriptionLifecycleEvent("subscription.payment_recovered", subscriptionId, tenantId);
    }

    public static SubscriptionLifecycleEvent entitlementsChanged(UUID subscriptionId, UUID tenantId) {
        return new SubscriptionLifecycleEvent("subscription.entitlements_changed", subscriptionId, tenantId);
    }

    public static SubscriptionLifecycleEvent limitExceeded(UUID subscriptionId, UUID tenantId) {
        return new SubscriptionLifecycleEvent("subscription.limit_exceeded", subscriptionId, tenantId);
    }
}
