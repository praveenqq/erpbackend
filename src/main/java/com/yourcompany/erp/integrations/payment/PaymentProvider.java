package com.yourcompany.erp.integrations.payment;

import com.yourcompany.erp.platform.subscriptions.domain.PaymentProviderType;

import java.util.Map;

public interface PaymentProvider {

    PaymentProviderType providerType();

    String createCustomer(PaymentCustomerRequest request);

    String createSubscription(PaymentSubscriptionRequest request);

    void cancelSubscription(String providerSubscriptionId);

    boolean verifyWebhookSignature(String payload, String signature, Map<String, String> headers);

    PaymentWebhookResult handleWebhook(String eventType, String payload);
}
