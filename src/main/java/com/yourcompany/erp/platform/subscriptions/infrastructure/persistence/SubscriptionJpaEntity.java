package com.yourcompany.erp.platform.subscriptions.infrastructure.persistence;

import com.yourcompany.erp.platform.subscriptions.domain.PaymentProviderType;
import com.yourcompany.erp.platform.subscriptions.domain.SubscriptionBillingCycle;
import com.yourcompany.erp.platform.subscriptions.domain.SubscriptionStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "subscriptions")
@Getter
@Setter
public class SubscriptionJpaEntity {

    @Id
    @Column(nullable = false, updatable = false)
    private UUID id;

    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;

    @Column(name = "plan_id", nullable = false)
    private UUID planId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private SubscriptionStatus status;

    @Enumerated(EnumType.STRING)
    @Column(name = "billing_cycle", nullable = false, length = 32)
    private SubscriptionBillingCycle billingCycle = SubscriptionBillingCycle.MONTHLY;

    @Column(name = "starts_at", nullable = false)
    private Instant startsAt;

    @Column(name = "ends_at")
    private Instant endsAt;

    @Column(name = "current_period_start")
    private Instant currentPeriodStart;

    @Column(name = "current_period_end")
    private Instant currentPeriodEnd;

    @Column(name = "trial_start")
    private Instant trialStart;

    @Column(name = "trial_end")
    private Instant trialEnd;

    @Column(name = "cancel_at_period_end", nullable = false)
    private boolean cancelAtPeriodEnd;

    @Column(name = "cancelled_at")
    private Instant cancelledAt;

    @Column(name = "suspension_reason", columnDefinition = "TEXT")
    private String suspensionReason;

    @Column(name = "grace_period_end")
    private Instant gracePeriodEnd;

    @Column(name = "renewal_at")
    private Instant renewalAt;

    @Column(name = "plan_version_id")
    private UUID planVersionId;

    @Column(name = "plan_version", nullable = false)
    private int planVersion = 1;

    @Column(nullable = false, length = 8)
    private String currency = "USD";

    @Column(name = "billing_country", length = 8)
    private String billingCountry;

    @Column(name = "billing_email")
    private String billingEmail;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_provider", nullable = false, length = 32)
    private PaymentProviderType paymentProvider = PaymentProviderType.MANUAL;

    @Column(name = "provider_customer_id", length = 128)
    private String providerCustomerId;

    @Column(name = "provider_subscription_id", length = 128)
    private String providerSubscriptionId;

    @Column(name = "plan_code", length = 64)
    private String planCode;

    @Column(name = "plan_name")
    private String planName;

    @Column(name = "price_amount")
    private BigDecimal priceAmount;

    @Column(name = "included_modules_snapshot", columnDefinition = "jsonb")
    private String includedModulesSnapshot = "[]";

    @Column(name = "limits_snapshot", columnDefinition = "jsonb")
    private String limitsSnapshot = "{}";

    @Column(columnDefinition = "jsonb")
    private String metadata = "{}";

    @Column(name = "is_current", nullable = false)
    private boolean current = true;

    @Column(name = "auto_renewal_enabled", nullable = false)
    private boolean autoRenewalEnabled = true;

    @Column(name = "created_by")
    private UUID createdBy;

    @Column(name = "updated_by")
    private UUID updatedBy;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Instant.now();

    @Version
    @Column(nullable = false)
    private long version;
}
