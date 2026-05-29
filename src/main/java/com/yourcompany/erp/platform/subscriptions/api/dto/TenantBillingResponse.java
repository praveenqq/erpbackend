package com.yourcompany.erp.platform.subscriptions.api.dto;

import com.yourcompany.erp.platform.subscriptions.application.SubscriptionBillingQueryService;
import com.yourcompany.erp.platform.subscriptions.infrastructure.persistence.SubscriptionInvoiceJpaEntity;
import com.yourcompany.erp.platform.subscriptions.infrastructure.persistence.SubscriptionPaymentJpaEntity;
import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Value
@Builder
public class TenantBillingResponse {

    SubscriptionResponse subscription;
    List<InvoiceSummary> invoices;
    List<PaymentSummary> payments;

    public static TenantBillingResponse from(SubscriptionBillingQueryService.BillingSnapshot snapshot) {
        return TenantBillingResponse.builder()
                .subscription(snapshot.subscription() != null
                        ? SubscriptionResponse.from(snapshot.subscription()) : null)
                .invoices(snapshot.invoices().stream().map(InvoiceSummary::from).toList())
                .payments(snapshot.payments().stream().map(PaymentSummary::from).toList())
                .build();
    }

    @Value
    @Builder
    public static class InvoiceSummary {
        UUID id;
        String invoiceNumber;
        BigDecimal totalAmount;
        String currency;
        String status;
        Instant dueDate;
        Instant paidAt;

        static InvoiceSummary from(SubscriptionInvoiceJpaEntity entity) {
            return InvoiceSummary.builder()
                    .id(entity.getId())
                    .invoiceNumber(entity.getInvoiceNumber())
                    .totalAmount(entity.getTotalAmount())
                    .currency(entity.getCurrency())
                    .status(entity.getStatus())
                    .dueDate(entity.getDueDate())
                    .paidAt(entity.getPaidAt())
                    .build();
        }
    }

    @Value
    @Builder
    public static class PaymentSummary {
        UUID id;
        BigDecimal amount;
        String currency;
        String status;
        Instant paidAt;
        String failedReason;

        static PaymentSummary from(SubscriptionPaymentJpaEntity entity) {
            return PaymentSummary.builder()
                    .id(entity.getId())
                    .amount(entity.getAmount())
                    .currency(entity.getCurrency())
                    .status(entity.getStatus())
                    .paidAt(entity.getPaidAt())
                    .failedReason(entity.getFailedReason())
                    .build();
        }
    }
}
