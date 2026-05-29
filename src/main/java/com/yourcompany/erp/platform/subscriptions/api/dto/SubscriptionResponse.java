package com.yourcompany.erp.platform.subscriptions.api.dto;

import com.yourcompany.erp.platform.subscriptions.domain.*;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Getter
@Builder
public class SubscriptionResponse {

    private final UUID id;
    private final UUID tenantId;
    private final UUID planId;
    private final SubscriptionStatus status;
    private final SubscriptionBillingCycle billingCycle;
    private final Instant currentPeriodStart;
    private final Instant currentPeriodEnd;
    private final Instant trialStart;
    private final Instant trialEnd;
    private final boolean cancelAtPeriodEnd;
    private final Instant renewalAt;
    private final String planCode;
    private final String planName;
    private final BigDecimal priceAmount;
    private final String currency;
    private final PaymentProviderType paymentProvider;
    private final boolean current;

    public static SubscriptionResponse from(com.yourcompany.erp.platform.subscriptions.domain.Subscription s) {
        return SubscriptionResponse.builder()
                .id(s.getId())
                .tenantId(s.getTenantId())
                .planId(s.getPlanId())
                .status(s.getStatus())
                .billingCycle(s.getBillingCycle())
                .currentPeriodStart(s.getCurrentPeriodStart())
                .currentPeriodEnd(s.getCurrentPeriodEnd())
                .trialStart(s.getTrialStart())
                .trialEnd(s.getTrialEnd())
                .cancelAtPeriodEnd(s.isCancelAtPeriodEnd())
                .renewalAt(s.getRenewalAt())
                .planCode(s.getPlanCode())
                .planName(s.getPlanName())
                .priceAmount(s.getPriceAmount())
                .currency(s.getCurrency())
                .paymentProvider(s.getPaymentProvider())
                .current(s.isCurrent())
                .build();
    }
}
