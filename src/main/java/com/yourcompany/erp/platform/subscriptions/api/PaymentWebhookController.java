package com.yourcompany.erp.platform.subscriptions.api;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.yourcompany.erp.platform.subscriptions.application.PaymentWebhookService;
import com.yourcompany.erp.platform.subscriptions.domain.PaymentProviderType;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.Map;

@RestController
@RequestMapping("/v1/webhooks")
@RequiredArgsConstructor
public class PaymentWebhookController {

    private final PaymentWebhookService paymentWebhookService;
    private final ObjectMapper objectMapper;

    @PostMapping("/stripe")
    public ResponseEntity<Void> stripe(@RequestBody String payload,
                                       @RequestHeader(value = "Stripe-Signature", required = false) String signature) {
        String eventType = extractEventType(payload, "stripe.event");
        paymentWebhookService.process(PaymentProviderType.STRIPE, eventType,
                extractEventId(payload), payload, signature, Map.of());
        return ResponseEntity.ok().build();
    }

    @PostMapping("/razorpay")
    public ResponseEntity<Void> razorpay(@RequestBody String payload,
                                         @RequestHeader(value = "X-Razorpay-Signature", required = false) String signature) {
        String eventType = extractEventType(payload, "razorpay.event");
        paymentWebhookService.process(PaymentProviderType.RAZORPAY, eventType,
                extractEventId(payload), payload, signature, Map.of());
        return ResponseEntity.ok().build();
    }

    private String extractEventType(String payload, String fallback) {
        try {
            JsonNode root = objectMapper.readTree(payload);
            if (root.has("type")) {
                return root.get("type").asText();
            }
            if (root.has("event")) {
                return root.get("event").asText();
            }
        } catch (Exception ignored) {
        }
        return fallback;
    }

    private String extractEventId(String payload) {
        try {
            JsonNode root = objectMapper.readTree(payload);
            if (root.has("id")) {
                return root.get("id").asText();
            }
        } catch (Exception ignored) {
        }
        return sha256(payload);
    }

    private String sha256(String payload) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(payload.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception ex) {
            return payload.hashCode() + "";
        }
    }
}
