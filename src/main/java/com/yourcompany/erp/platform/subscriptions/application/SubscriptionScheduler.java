package com.yourcompany.erp.platform.subscriptions.application;

import com.yourcompany.erp.platform.subscriptions.domain.Subscription;
import com.yourcompany.erp.platform.subscriptions.domain.SubscriptionStatus;
import com.yourcompany.erp.platform.subscriptions.infrastructure.persistence.SubscriptionJpaEntity;
import com.yourcompany.erp.platform.subscriptions.infrastructure.persistence.SubscriptionMapper;
import com.yourcompany.erp.platform.subscriptions.infrastructure.persistence.SubscriptionPersistence;
import com.yourcompany.erp.platform.subscriptions.infrastructure.persistence.SubscriptionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class SubscriptionScheduler {

    private final SubscriptionRepository subscriptionRepository;
    private final SubscriptionMapper subscriptionMapper;
    private final SubscriptionPersistence subscriptionPersistence;
    private final SubscriptionEntitlementSyncService entitlementSyncService;
    private final PaymentRetryService paymentRetryService;
    private final PaymentWebhookService paymentWebhookService;
    private final SubscriptionUsageService usageService;
    private final EntitlementMismatchDetector mismatchDetector;
    private final SubscriptionInvoiceService invoiceService;

    @Scheduled(cron = "0 0 * * * *")
    @Transactional
    public void expireTrialsAndSubscriptions() {
        Instant now = Instant.now();
        List<SubscriptionJpaEntity> trialing = subscriptionRepository.findAll().stream()
                .filter(s -> s.getStatus() == SubscriptionStatus.TRIALING)
                .filter(s -> s.getTrialEnd() != null && s.getTrialEnd().isBefore(now))
                .toList();
        for (SubscriptionJpaEntity entity : trialing) {
            Subscription sub = subscriptionMapper.toDomain(entity);
            sub.expire();
            subscriptionPersistence.save(sub);
            entitlementSyncService.syncFromSubscription(sub);
            log.info("Expired trial subscription {}", sub.getId());
        }
    }

    @Scheduled(cron = "0 30 * * * *")
    @Transactional
    public void expireGracePeriods() {
        Instant now = Instant.now();
        subscriptionRepository.findAll().stream()
                .filter(s -> s.getStatus() == SubscriptionStatus.GRACE_PERIOD)
                .filter(s -> s.getGracePeriodEnd() != null && s.getGracePeriodEnd().isBefore(now))
                .forEach(entity -> {
                    Subscription sub = subscriptionMapper.toDomain(entity);
                    sub.suspend("Grace period expired");
                    subscriptionPersistence.save(sub);
                    entitlementSyncService.syncFromSubscription(sub);
                });
    }

    @Scheduled(cron = "0 15 * * * *")
    @Transactional
    public void renewDueSubscriptions() {
        Instant now = Instant.now();
        subscriptionRepository.findByStatusAndRenewalAtBefore(SubscriptionStatus.ACTIVE, now).stream()
                .filter(SubscriptionJpaEntity::isAutoRenewalEnabled)
                .forEach(entity -> {
                    Subscription sub = subscriptionMapper.toDomain(entity);
                    sub.renew();
                    subscriptionPersistence.save(sub);
                    invoiceService.createInvoice(sub, sub.getPriceAmount(), sub.getCurrency(), now.plusSeconds(86400 * 7));
                    log.info("Renewed subscription {}", sub.getId());
                });
    }

    @Scheduled(cron = "0 45 * * * *")
    public void retryFailedPayments() {
        paymentRetryService.retryFailedPayments();
    }

    @Scheduled(cron = "0 5 0 1 * *")
    public void resetMonthlyUsage() {
        usageService.resetMonthlyCounters();
    }

    @Scheduled(cron = "0 10 * * * *")
    public void repairEntitlementMismatches() {
        int repaired = mismatchDetector.repairAll();
        if (repaired > 0) {
            log.info("Repaired {} entitlement mismatches", repaired);
        }
    }

    @Scheduled(cron = "0 20 * * * *")
    public void retryFailedWebhooks() {
        paymentWebhookService.retryFailed();
    }

    @Scheduled(cron = "0 55 * * * *")
    @Transactional(readOnly = true)
    public void subscriptionHealthCheck() {
        long invalid = subscriptionRepository.findAll().stream()
                .filter(SubscriptionJpaEntity::isCurrent)
                .filter(s -> s.getCurrentPeriodStart() != null && s.getCurrentPeriodEnd() != null)
                .filter(s -> !s.getCurrentPeriodStart().isBefore(s.getCurrentPeriodEnd()))
                .count();
        if (invalid > 0) {
            log.warn("Found {} subscriptions with invalid billing periods", invalid);
        }
    }
}
