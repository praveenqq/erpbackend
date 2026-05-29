package com.yourcompany.erp.platform.subscriptions.api.dto;

import com.yourcompany.erp.platform.subscriptions.application.SubscriptionUsageService;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class SubscriptionUsageResponse {

    String counterCode;
    long currentValue;
    long limitValue;
    String periodKey;

    public static SubscriptionUsageResponse from(SubscriptionUsageService.UsageCounterSnapshot snapshot) {
        return SubscriptionUsageResponse.builder()
                .counterCode(snapshot.counterCode())
                .currentValue(snapshot.currentValue())
                .limitValue(snapshot.limitValue())
                .periodKey(snapshot.periodKey())
                .build();
    }
}
