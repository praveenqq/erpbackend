package com.yourcompany.erp.platform.subscriptions.application;

import com.yourcompany.erp.platform.subscriptions.domain.Subscription;
import com.yourcompany.erp.platform.subscriptions.infrastructure.persistence.SubscriptionInvoiceJpaEntity;
import com.yourcompany.erp.platform.subscriptions.infrastructure.persistence.SubscriptionInvoiceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SubscriptionInvoiceService {

    private final SubscriptionInvoiceRepository invoiceRepository;
    private final InvoiceNumberGenerator invoiceNumberGenerator;

    @Transactional
    public SubscriptionInvoiceJpaEntity createInvoice(Subscription subscription, BigDecimal amount,
                                                      String currency, Instant dueDate) {
        SubscriptionInvoiceJpaEntity invoice = new SubscriptionInvoiceJpaEntity();
        invoice.setTenantId(subscription.getTenantId());
        invoice.setSubscriptionId(subscription.getId());
        invoice.setInvoiceNumber(invoiceNumberGenerator.next(subscription.getTenantId()));
        invoice.setAmount(amount);
        invoice.setTaxAmount(BigDecimal.ZERO);
        invoice.setTotalAmount(amount);
        invoice.setCurrency(currency);
        invoice.setStatus("OPEN");
        invoice.setDueDate(dueDate);
        return invoiceRepository.save(invoice);
    }

    @Transactional
    public SubscriptionInvoiceJpaEntity markPaid(UUID invoiceId, String providerInvoiceId) {
        SubscriptionInvoiceJpaEntity invoice = invoiceRepository.findById(invoiceId).orElseThrow();
        invoice.setStatus("PAID");
        invoice.setPaidAt(Instant.now());
        invoice.setProviderInvoiceId(providerInvoiceId);
        return invoiceRepository.save(invoice);
    }

    @Transactional(readOnly = true)
    public List<SubscriptionInvoiceJpaEntity> listBySubscription(UUID subscriptionId) {
        return invoiceRepository.findBySubscriptionIdOrderByCreatedAtDesc(subscriptionId);
    }

    @Transactional(readOnly = true)
    public List<SubscriptionInvoiceJpaEntity> listByTenant(UUID tenantId) {
        return invoiceRepository.findByTenantIdOrderByCreatedAtDesc(tenantId);
    }
}
