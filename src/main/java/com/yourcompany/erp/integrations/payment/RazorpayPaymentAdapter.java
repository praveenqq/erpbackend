package com.yourcompany.erp.integrations.payment;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.yourcompany.erp.platform.subscriptions.domain.PaymentProviderType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class RazorpayPaymentAdapter implements PaymentProvider {

    private final ObjectMapper objectMapper;

    @Override
    public PaymentProviderType providerType() {
        return PaymentProviderType.RAZORPAY;
    }

    @Override
    public String createCustomer(PaymentCustomerRequest request) {
        return "rzp_cust_" + request.tenantId();
    }

    @Override
    public String createSubscription(PaymentSubscriptionRequest request) {
        return "rzp_sub_" + request.tenantId();
    }

    @Override
    public void cancelSubscription(String providerSubscriptionId) {
    }

    @Override
    public boolean verifyWebhookSignature(String payload, String signature, Map<String, String> headers) {
        return signature != null && !signature.isBlank();
    }

    @Override
    public PaymentWebhookResult handleWebhook(String eventType, String payload) {
        try {
            JsonNode root = objectMapper.readTree(payload);
            String type = root.path("event").asText(eventType);
            JsonNode entity = root.path("payload").path("payment").path("entity");
            if (entity.isMissingNode()) {
                entity = root.path("payload").path("subscription").path("entity");
            }
            String subscriptionId = textOrNull(entity, "subscription_id");
            String paymentId = textOrNull(entity, "id");
            BigDecimal amount = entity.has("amount")
                    ? BigDecimal.valueOf(entity.path("amount").asLong(), 2)
                    : BigDecimal.ZERO;
            String currency = textOrNull(entity, "currency");
            if (type.contains("payment.failed")) {
                return new PaymentWebhookResult("payment_failed", subscriptionId, null, null, paymentId,
                        amount, currency, textOrNull(entity, "error_description"), true);
            }
            if (type.contains("payment.captured") || type.contains("subscription.charged")) {
                String action = type.contains("subscription") ? "subscription_renewed" : "payment_success";
                return new PaymentWebhookResult(action, subscriptionId, null, null, paymentId,
                        amount, currency, null, true);
            }
            if (type.contains("subscription.cancelled")) {
                return new PaymentWebhookResult("subscription_cancelled", subscriptionId, null, null, paymentId,
                        amount, currency, null, true);
            }
            if (type.contains("refund.processed")) {
                return new PaymentWebhookResult("refund_processed", subscriptionId, null, null, paymentId,
                        amount, currency, null, true);
            }
        } catch (Exception ignored) {
        }
        return PaymentWebhookResult.ignored();
    }

    private String textOrNull(JsonNode node, String field) {
        return node.hasNonNull(field) ? node.get(field).asText() : null;
    }
}
