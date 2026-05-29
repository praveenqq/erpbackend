package com.yourcompany.erp.platform.subscriptions.infrastructure.observability;

import com.yourcompany.erp.platform.subscriptions.domain.SubscriptionStatus;
import com.yourcompany.erp.platform.subscriptions.infrastructure.persistence.PaymentWebhookEventRepository;
import com.yourcompany.erp.platform.subscriptions.infrastructure.persistence.SubscriptionRepository;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Tags;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SubscriptionMetricsRecorder {

    private final MeterRegistry meterRegistry;
    private final SubscriptionRepository subscriptionRepository;
    private final PaymentWebhookEventRepository webhookEventRepository;

    @PostConstruct
    void registerGauges() {
        for (SubscriptionStatus status : SubscriptionStatus.values()) {
            meterRegistry.gauge("erp.subscriptions.by_status",
                    Tags.of("status", status.name()),
                    subscriptionRepository,
                    r -> r.countByStatus(status));
        }
        meterRegistry.gauge("erp.subscriptions.past_due_count", subscriptionRepository,
                r -> r.countByStatus(SubscriptionStatus.PAST_DUE));
        meterRegistry.gauge("erp.subscriptions.grace_period_count", subscriptionRepository,
                r -> r.countByStatus(SubscriptionStatus.GRACE_PERIOD));
        meterRegistry.gauge("erp.subscriptions.failed_webhooks", webhookEventRepository,
                r -> r.countByStatus("FAILED"));
    }
}
