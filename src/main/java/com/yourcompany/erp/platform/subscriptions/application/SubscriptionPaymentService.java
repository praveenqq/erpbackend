package com.yourcompany.erp.platform.subscriptions.application;

import com.yourcompany.erp.integrations.payment.PaymentWebhookResult;
import com.yourcompany.erp.platform.subscriptions.domain.Subscription;
import com.yourcompany.erp.platform.subscriptions.infrastructure.persistence.SubscriptionPaymentJpaEntity;
import com.yourcompany.erp.platform.subscriptions.infrastructure.persistence.SubscriptionPaymentRepository;
import com.yourcompany.erp.platform.subscriptions.infrastructure.persistence.SubscriptionRefundJpaEntity;
import com.yourcompany.erp.platform.subscriptions.infrastructure.persistence.SubscriptionRefundRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SubscriptionPaymentService {

    private final SubscriptionPaymentRepository paymentRepository;
    private final SubscriptionRefundRepository refundRepository;

    @Transactional
    public SubscriptionPaymentJpaEntity recordSuccess(UUID tenantId, UUID subscriptionId, UUID invoiceId,
                                                      PaymentWebhookResult result) {
        SubscriptionPaymentJpaEntity payment = new SubscriptionPaymentJpaEntity();
        payment.setTenantId(tenantId);
        payment.setSubscriptionId(subscriptionId);
        payment.setInvoiceId(invoiceId);
        payment.setAmount(result.amount() != null ? result.amount() : BigDecimal.ZERO);
        payment.setCurrency(result.currency() != null ? result.currency() : "USD");
        payment.setStatus("SUCCEEDED");
        payment.setProviderPaymentId(result.providerPaymentId());
        payment.setPaidAt(Instant.now());
        return paymentRepository.save(payment);
    }

    @Transactional
    public SubscriptionPaymentJpaEntity recordFailure(UUID tenantId, UUID subscriptionId, UUID invoiceId,
                                                      PaymentWebhookResult result) {
        SubscriptionPaymentJpaEntity payment = new SubscriptionPaymentJpaEntity();
        payment.setTenantId(tenantId);
        payment.setSubscriptionId(subscriptionId);
        payment.setInvoiceId(invoiceId);
        payment.setAmount(result.amount() != null ? result.amount() : BigDecimal.ZERO);
        payment.setCurrency(result.currency() != null ? result.currency() : "USD");
        payment.setStatus("FAILED");
        payment.setFailedReason(result.failureReason());
        return paymentRepository.save(payment);
    }

    @Transactional
    public SubscriptionRefundJpaEntity recordRefund(UUID paymentId, PaymentWebhookResult result) {
        SubscriptionRefundJpaEntity refund = new SubscriptionRefundJpaEntity();
        refund.setPaymentId(paymentId);
        refund.setAmount(result.amount() != null ? result.amount() : BigDecimal.ZERO);
        refund.setCurrency(result.currency() != null ? result.currency() : "USD");
        refund.setStatus("PROCESSED");
        refund.setProviderRefundId(result.providerPaymentId());
        return refundRepository.save(refund);
    }

    @Transactional(readOnly = true)
    public List<SubscriptionPaymentJpaEntity> listBySubscription(UUID subscriptionId) {
        return paymentRepository.findBySubscriptionIdOrderByCreatedAtDesc(subscriptionId);
    }
}
