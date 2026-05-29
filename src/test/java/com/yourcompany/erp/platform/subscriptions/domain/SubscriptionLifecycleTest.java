package com.yourcompany.erp.platform.subscriptions.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class SubscriptionLifecycleTest {

    @Test
    void trialToActive() {
        Subscription sub = Subscription.createDraft(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(),
                "STD", "Standard", BigDecimal.TEN, "USD", SubscriptionBillingCycle.MONTHLY, null);
        sub.startTrial(14);
        assertEquals(SubscriptionStatus.TRIALING, sub.getStatus());
        sub.activate();
        assertEquals(SubscriptionStatus.ACTIVE, sub.getStatus());
        assertTrue(sub.allowsAccess());
    }

    @Test
    void pastDueGraceAndSuspend() {
        Subscription sub = activeSubscription();
        sub.markPastDue();
        assertEquals(SubscriptionStatus.PAST_DUE, sub.getStatus());
        sub.enterGracePeriod(7);
        assertEquals(SubscriptionStatus.GRACE_PERIOD, sub.getStatus());
        sub.suspend("non-payment");
        assertEquals(SubscriptionStatus.SUSPENDED, sub.getStatus());
        assertFalse(sub.allowsAccess());
    }

    @Test
    void cancelAndEnd() {
        Subscription sub = activeSubscription();
        sub.cancel("churn", true);
        assertEquals(SubscriptionStatus.CANCELLED, sub.getStatus());
        sub.end();
        assertEquals(SubscriptionStatus.ENDED, sub.getStatus());
    }

    private Subscription activeSubscription() {
        Subscription sub = Subscription.createDraft(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(),
                "STD", "Standard", BigDecimal.TEN, "USD", SubscriptionBillingCycle.MONTHLY, null);
        sub.startTrial(14);
        sub.activate();
        return sub;
    }
}
