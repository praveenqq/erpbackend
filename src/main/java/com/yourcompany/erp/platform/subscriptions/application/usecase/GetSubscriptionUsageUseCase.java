package com.yourcompany.erp.platform.subscriptions.application.usecase;

import com.yourcompany.erp.platform.subscriptions.application.SubscriptionUsageService;
import com.yourcompany.erp.platform.subscriptions.infrastructure.persistence.SubscriptionPersistence;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class GetSubscriptionUsageUseCase {

    private final SubscriptionPersistence subscriptionPersistence;
    private final SubscriptionUsageService usageService;

    @Transactional(readOnly = true)
    public List<SubscriptionUsageService.UsageCounterSnapshot> execute(UUID subscriptionId) {
        var sub = subscriptionPersistence.getById(subscriptionId);
        return usageService.getUsage(sub.getTenantId());
    }
}
