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
public class StripePaymentAdapter implements PaymentProvider {

    private final ObjectMapper objectMapper;

    @Override
    public PaymentProviderType providerType() {
        return PaymentProviderType.STRIPE;
    }

    @Override
    public String createCustomer(PaymentCustomerRequest request) {
        return "stripe_cust_" + request.tenantId();
    }

    @Override
    public String createSubscription(PaymentSubscriptionRequest request) {
        return "stripe_sub_" + request.tenantId();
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
            String type = root.path("type").asText(eventType);
            JsonNode object = root.path("data").path("object");
            String subscriptionId = textOrNull(object, "subscription");
            if (subscriptionId == null) {
                subscriptionId = textOrNull(object, "id");
            }
            String invoiceId = textOrNull(object, "invoice");
            String paymentId = textOrNull(object, "payment_intent");
            BigDecimal amount = object.has("amount_paid")
                    ? BigDecimal.valueOf(object.path("amount_paid").asLong(), 2)
                    : BigDecimal.ZERO;
            String currency = textOrNull(object, "currency");
            if (type.contains("payment_intent.payment_failed") || type.contains("invoice.payment_failed")) {
                return new PaymentWebhookResult("payment_failed", subscriptionId, null, invoiceId, paymentId,
                        amount, currency, textOrNull(object, "failure_message"), true);
            }
            if (type.contains("payment_intent.succeeded") || type.contains("invoice.payment_succeeded")
                    || type.contains("customer.subscription.updated")) {
                String action = type.contains("subscription") ? "subscription_renewed" : "payment_success";
                return new PaymentWebhookResult(action, subscriptionId, null, invoiceId, paymentId,
                        amount, currency, null, true);
            }
            if (type.contains("customer.subscription.deleted")) {
                return new PaymentWebhookResult("subscription_cancelled", subscriptionId, null, invoiceId, paymentId,
                        amount, currency, null, true);
            }
            if (type.contains("charge.dispute.created")) {
                return new PaymentWebhookResult("dispute_created", subscriptionId, null, invoiceId, paymentId,
                        amount, currency, null, true);
            }
            if (type.contains("charge.refunded")) {
                return new PaymentWebhookResult("refund_processed", subscriptionId, null, invoiceId, paymentId,
                        amount, currency, null, true);
            }
        } catch (Exception ignored) {
        }
        if (eventType.contains("payment") && eventType.contains("success")) {
            return new PaymentWebhookResult("payment_success", null, null, null, null, null, null, null, true);
        }
        return PaymentWebhookResult.ignored();
    }

    private String textOrNull(JsonNode node, String field) {
        return node.hasNonNull(field) ? node.get(field).asText() : null;
    }
}
