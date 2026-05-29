package com.yourcompany.erp.platform.subscriptions.domain;

public enum SubscriptionStatus {
    DRAFT,
    TRIALING,
    ACTIVE,
    PAST_DUE,
    GRACE_PERIOD,
    PAYMENT_FAILED,
    SUSPENDED,
    CANCELLED,
    EXPIRED,
    ENDED,
    PENDING_ACTIVATION,
    PENDING_PLAN_CHANGE;

    /** @deprecated use {@link #TRIALING} */
    @Deprecated
    public static final SubscriptionStatus TRIAL = TRIALING;

    public boolean allowsTenantAccess() {
        return this == TRIALING || this == ACTIVE || this == GRACE_PERIOD || this == PAST_DUE;
    }

    public boolean isTerminal() {
        return this == CANCELLED || this == EXPIRED || this == ENDED;
    }
}
