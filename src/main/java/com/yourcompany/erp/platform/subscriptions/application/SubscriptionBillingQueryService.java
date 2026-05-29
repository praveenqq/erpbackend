package com.yourcompany.erp.platform.subscriptions.application;

import com.yourcompany.erp.platform.subscriptions.infrastructure.persistence.SubscriptionInvoiceJpaEntity;
import com.yourcompany.erp.platform.subscriptions.infrastructure.persistence.SubscriptionPaymentJpaEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SubscriptionBillingQueryService {

    private final SubscriptionInvoiceService invoiceService;
    private final SubscriptionPaymentService paymentService;
    private final SubscriptionService subscriptionService;

    @Transactional(readOnly = true)
    public BillingSnapshot getBillingForTenant(UUID tenantId) {
        var sub = subscriptionService.getCurrent(tenantId);
        List<SubscriptionInvoiceJpaEntity> invoices = sub != null
                ? invoiceService.listBySubscription(sub.getId()) : List.of();
        List<SubscriptionPaymentJpaEntity> payments = sub != null
                ? paymentService.listBySubscription(sub.getId()) : List.of();
        return new BillingSnapshot(sub, invoices, payments);
    }

    public record BillingSnapshot(
            com.yourcompany.erp.platform.subscriptions.domain.Subscription subscription,
            List<SubscriptionInvoiceJpaEntity> invoices,
            List<SubscriptionPaymentJpaEntity> payments) {
    }
}
