package com.yourcompany.erp.integrations.payment;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.yourcompany.erp.platform.subscriptions.domain.PaymentProviderType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class ManualBillingAdapter implements PaymentProvider {

    private final ObjectMapper objectMapper;

    @Override
    public PaymentProviderType providerType() {
        return PaymentProviderType.MANUAL;
    }

    @Override
    public String createCustomer(PaymentCustomerRequest request) {
        return "manual_cust_" + request.tenantId();
    }

    @Override
    public String createSubscription(PaymentSubscriptionRequest request) {
        return "manual_sub_" + UUID.randomUUID();
    }

    @Override
    public void cancelSubscription(String providerSubscriptionId) {
    }

    @Override
    public boolean verifyWebhookSignature(String payload, String signature, Map<String, String> headers) {
        return true;
    }

    @Override
    public PaymentWebhookResult handleWebhook(String eventType, String payload) {
        try {
            JsonNode root = objectMapper.readTree(payload);
            String action = root.path("action").asText("IGNORED");
            String subscriptionId = textOrNull(root, "providerSubscriptionId");
            BigDecimal amount = root.has("amount")
                    ? root.get("amount").decimalValue()
                    : BigDecimal.ZERO;
            String currency = textOrNull(root, "currency");
            return new PaymentWebhookResult(action, subscriptionId, textOrNull(root, "providerCustomerId"),
                    textOrNull(root, "providerInvoiceId"), textOrNull(root, "providerPaymentId"),
                    amount, currency, textOrNull(root, "failureReason"), true);
        } catch (Exception ex) {
            return PaymentWebhookResult.ignored();
        }
    }

    private String textOrNull(JsonNode node, String field) {
        return node.hasNonNull(field) ? node.get(field).asText() : null;
    }
}
