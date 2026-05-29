package com.yourcompany.erp.platform.subscriptions.application;

import com.yourcompany.erp.integrations.payment.PaymentProvider;
import com.yourcompany.erp.integrations.payment.PaymentProviderRegistry;
import com.yourcompany.erp.integrations.payment.PaymentWebhookResult;
import com.yourcompany.erp.platform.subscriptions.domain.PaymentProviderType;
import com.yourcompany.erp.platform.subscriptions.domain.Subscription;
import com.yourcompany.erp.platform.subscriptions.infrastructure.persistence.PaymentWebhookEventJpaEntity;
import com.yourcompany.erp.platform.subscriptions.infrastructure.persistence.PaymentWebhookEventRepository;
import com.yourcompany.erp.platform.subscriptions.infrastructure.persistence.SubscriptionPersistence;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentWebhookService {

    private final PaymentWebhookEventRepository webhookEventRepository;
    private final PaymentProviderRegistry paymentProviderRegistry;
    private final SubscriptionLifecycleService subscriptionLifecycleService;
    private final SubscriptionPersistence subscriptionPersistence;
    private final DunningService dunningService;
    private final SubscriptionInvoiceService invoiceService;
    private final SubscriptionPaymentService paymentService;

    @Transactional
    public void process(PaymentProviderType provider, String eventType, String providerEventId,
                        String payload, String signature, Map<String, String> headers) {
        if (webhookEventRepository.existsByProviderAndProviderEventId(provider.name(), providerEventId)) {
            return;
        }
        PaymentProvider paymentProvider = paymentProviderRegistry.get(provider);
        boolean valid = paymentProvider.verifyWebhookSignature(payload, signature, headers);

        PaymentWebhookEventJpaEntity event = new PaymentWebhookEventJpaEntity();
        event.setProvider(provider.name());
        event.setEventType(eventType);
        event.setProviderEventId(providerEventId);
        event.setPayload(payload);
        event.setSignatureValid(valid);
        event.setStatus(valid ? "PROCESSING" : "REJECTED");
        webhookEventRepository.save(event);

        if (!valid) {
            return;
        }
        try {
            PaymentWebhookResult result = paymentProvider.handleWebhook(eventType, payload);
            applyResult(result);
            event.setStatus("PROCESSED");
            event.setProcessedAt(Instant.now());
        } catch (Exception ex) {
            event.setStatus("FAILED");
            event.setErrorMessage(ex.getMessage());
            event.setAttemptCount(event.getAttemptCount() + 1);
            log.error("Webhook processing failed for {} {}", provider, providerEventId, ex);
        }
        webhookEventRepository.save(event);
    }

    @Transactional
    public void retryFailed() {
        webhookEventRepository.findByStatusAndAttemptCountLessThan("FAILED", 5).forEach(event -> {
            try {
                PaymentProviderType provider = PaymentProviderType.valueOf(event.getProvider());
                PaymentProvider paymentProvider = paymentProviderRegistry.get(provider);
                if (!paymentProvider.verifyWebhookSignature(event.getPayload(), null, Map.of())) {
                    return;
                }
                PaymentWebhookResult result = paymentProvider.handleWebhook(event.getEventType(), event.getPayload());
                applyResult(result);
                event.setStatus("PROCESSED");
                event.setProcessedAt(Instant.now());
            } catch (Exception ex) {
                event.setAttemptCount(event.getAttemptCount() + 1);
                event.setErrorMessage(ex.getMessage());
            }
            webhookEventRepository.save(event);
        });
    }

    private void applyResult(PaymentWebhookResult result) {
        if (result == null || !result.success() || "IGNORED".equalsIgnoreCase(result.action())) {
            return;
        }
        Subscription subscription = resolveSubscription(result);
        if (subscription == null) {
            log.warn("No subscription found for webhook action {}", result.action());
            return;
        }
        switch (result.action().toLowerCase()) {
            case "payment_success", "subscription_renewed", "invoice_paid" -> handlePaymentSuccess(subscription, result);
            case "payment_failed", "invoice_failed" -> dunningService.handlePaymentFailed(subscription, result);
            case "subscription_cancelled" -> subscriptionLifecycleService.cancel(
                    subscription.getId(), "Provider cancelled", true, null);
            case "refund_processed" -> paymentService.recordRefund(UUID.randomUUID(), result);
            case "dispute_created" -> handleDispute(subscription);
            default -> log.debug("Unhandled webhook action {}", result.action());
        }
    }

    private Subscription resolveSubscription(PaymentWebhookResult result) {
        if (result.providerSubscriptionId() != null && !result.providerSubscriptionId().isBlank()) {
            return subscriptionPersistence.findByProviderSubscriptionId(result.providerSubscriptionId())
                    .orElse(null);
        }
        return null;
    }

    private void handlePaymentSuccess(Subscription subscription, PaymentWebhookResult result) {
        switch (subscription.getStatus()) {
            case TRIALING, PENDING_ACTIVATION, DRAFT, PAYMENT_FAILED, PAST_DUE, GRACE_PERIOD -> {
                dunningService.handlePaymentRecovered(subscription, result);
                subscriptionLifecycleService.activate(subscription.getId(), null);
            }
            case ACTIVE -> subscriptionLifecycleService.renew(subscription.getId(), null);
            default -> dunningService.handlePaymentRecovered(subscription, result);
        }
        if (result.providerInvoiceId() != null) {
            invoiceService.listBySubscription(subscription.getId()).stream()
                    .filter(inv -> result.providerInvoiceId().equals(inv.getProviderInvoiceId())
                            || "OPEN".equals(inv.getStatus()))
                    .findFirst()
                    .ifPresent(inv -> invoiceService.markPaid(inv.getId(), result.providerInvoiceId()));
        }
        paymentService.recordSuccess(subscription.getTenantId(), subscription.getId(), null, result);
    }

    private void handleDispute(Subscription subscription) {
        Subscription sub = subscriptionPersistence.getByIdForUpdate(subscription.getId());
        sub.flagDispute();
        subscriptionPersistence.save(sub);
    }
}
