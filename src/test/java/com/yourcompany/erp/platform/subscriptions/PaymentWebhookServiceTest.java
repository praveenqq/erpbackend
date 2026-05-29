package com.yourcompany.erp.platform.subscriptions;

import com.yourcompany.erp.integrations.payment.PaymentProvider;
import com.yourcompany.erp.integrations.payment.PaymentProviderRegistry;
import com.yourcompany.erp.platform.subscriptions.application.DunningService;
import com.yourcompany.erp.platform.subscriptions.application.PaymentWebhookService;
import com.yourcompany.erp.platform.subscriptions.application.SubscriptionInvoiceService;
import com.yourcompany.erp.platform.subscriptions.application.SubscriptionLifecycleService;
import com.yourcompany.erp.platform.subscriptions.application.SubscriptionPaymentService;
import com.yourcompany.erp.platform.subscriptions.domain.PaymentProviderType;
import com.yourcompany.erp.platform.subscriptions.infrastructure.persistence.PaymentWebhookEventRepository;
import com.yourcompany.erp.platform.subscriptions.infrastructure.persistence.SubscriptionPersistence;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PaymentWebhookServiceTest {

    @Mock
    private PaymentWebhookEventRepository webhookEventRepository;
    @Mock
    private PaymentProviderRegistry paymentProviderRegistry;
    @Mock
    private SubscriptionLifecycleService lifecycleService;
    @Mock
    private SubscriptionPersistence subscriptionPersistence;
    @Mock
    private DunningService dunningService;
    @Mock
    private SubscriptionInvoiceService invoiceService;
    @Mock
    private SubscriptionPaymentService paymentService;
    @Mock
    private PaymentProvider paymentProvider;

    @InjectMocks
    private PaymentWebhookService paymentWebhookService;

    @Test
    void ignoresDuplicateWebhookEvents() {
        when(webhookEventRepository.existsByProviderAndProviderEventId("STRIPE", "evt_1")).thenReturn(true);
        paymentWebhookService.process(PaymentProviderType.STRIPE, "payment_success", "evt_1", "{}", "sig", Map.of());
        verify(webhookEventRepository, never()).save(any());
    }

    @Test
    void rejectsInvalidSignature() {
        when(webhookEventRepository.existsByProviderAndProviderEventId(any(), any())).thenReturn(false);
        when(paymentProviderRegistry.get(PaymentProviderType.STRIPE)).thenReturn(paymentProvider);
        when(paymentProvider.verifyWebhookSignature(any(), any(), any())).thenReturn(false);
        paymentWebhookService.process(PaymentProviderType.STRIPE, "payment_success", "evt_2", "{}", null, Map.of());
        verify(paymentProvider, never()).handleWebhook(any(), any());
    }
}
