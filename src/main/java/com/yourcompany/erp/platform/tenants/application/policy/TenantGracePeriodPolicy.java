package com.yourcompany.erp.platform.tenants.application.policy;

import com.yourcompany.erp.platform.subscriptions.domain.Subscription;
import com.yourcompany.erp.platform.subscriptions.domain.SubscriptionStatus;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;

@Component
public class TenantGracePeriodPolicy {

    private static final Duration GRACE_PERIOD = Duration.ofDays(7);

    public boolean isInGracePeriod(Subscription subscription) {
        if (subscription == null) {
            return false;
        }
        if (subscription.getStatus() == SubscriptionStatus.GRACE_PERIOD) {
            return subscription.getGracePeriodEnd() == null
                    || subscription.getGracePeriodEnd().isAfter(Instant.now());
        }
        if (subscription.getStatus() == SubscriptionStatus.EXPIRED
                || subscription.getStatus() == SubscriptionStatus.PAST_DUE) {
            Instant anchor = subscription.getGracePeriodEnd() != null
                    ? subscription.getGracePeriodEnd()
                    : subscription.getCurrentPeriodEnd();
            if (anchor == null) {
                return false;
            }
            return anchor.plus(GRACE_PERIOD).isAfter(Instant.now());
        }
        return false;
    }
}
