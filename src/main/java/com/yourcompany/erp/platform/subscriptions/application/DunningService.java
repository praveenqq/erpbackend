package com.yourcompany.erp.platform.subscriptions.application;

import com.yourcompany.erp.integrations.payment.PaymentWebhookResult;
import com.yourcompany.erp.platform.subscriptions.domain.Subscription;
import com.yourcompany.erp.platform.subscriptions.domain.event.SubscriptionLifecycleEvent;
import com.yourcompany.erp.platform.subscriptions.infrastructure.persistence.SubscriptionPersistence;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class DunningService {

    public static final int GRACE_PERIOD_DAYS = 7;
    public static final int MAX_RETRIES = 3;

    private final SubscriptionPersistence subscriptionPersistence;
    private final SubscriptionEntitlementSyncService entitlementSyncService;
    private final SubscriptionLifecycleNotifier lifecycleNotifier;
    private final SubscriptionPaymentService paymentService;

    @Transactional
    public Subscription handlePaymentFailed(Subscription subscription, PaymentWebhookResult result) {
        Subscription sub = subscriptionPersistence.getByIdForUpdate(subscription.getId());
        String oldStatus = sub.getStatus().name();
        sub.markPastDue();
        sub.enterGracePeriod(GRACE_PERIOD_DAYS);
        sub = subscriptionPersistence.save(sub);
        paymentService.recordFailure(sub.getTenantId(), sub.getId(), null, result);
        entitlementSyncService.syncFromSubscription(sub);
        lifecycleNotifier.notifyLifecycle(sub.getId(), sub.getTenantId(), "PAYMENT_FAILED", null,
                oldStatus, sub.getStatus().name(), result.failureReason(),
                SubscriptionLifecycleEvent.paymentFailed(sub.getId(), sub.getTenantId()));
        lifecycleNotifier.notifyLifecycle(sub.getId(), sub.getTenantId(), "GRACE_PERIOD_STARTED", null,
                null, sub.getGracePeriodEnd() != null ? sub.getGracePeriodEnd().toString() : null, null,
                SubscriptionLifecycleEvent.gracePeriodStarted(sub.getId(), sub.getTenantId()));
        log.warn("Payment failed for subscription {} tenant {}", sub.getId(), sub.getTenantId());
        return sub;
    }

    @Transactional
    public Subscription handlePaymentRecovered(Subscription subscription, PaymentWebhookResult result) {
        Subscription sub = subscriptionPersistence.getByIdForUpdate(subscription.getId());
        String oldStatus = sub.getStatus().name();
        sub.recoverPayment();
        sub = subscriptionPersistence.save(sub);
        paymentService.recordSuccess(sub.getTenantId(), sub.getId(), null, result);
        entitlementSyncService.syncFromSubscription(sub);
        lifecycleNotifier.notifyLifecycle(sub.getId(), sub.getTenantId(), "PAYMENT_RECOVERED", null,
                oldStatus, sub.getStatus().name(), null,
                SubscriptionLifecycleEvent.paymentRecovered(sub.getId(), sub.getTenantId()));
        return sub;
    }
}
