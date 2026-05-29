package com.yourcompany.erp.platform.subscriptions.domain;

import com.yourcompany.erp.common.exception.DomainException;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

/**
 * Subscription aggregate — lifecycle changes only through domain methods.
 */
public class Subscription {

    private final UUID id;
    private final UUID tenantId;
    private UUID planId;
    private SubscriptionStatus status;
    private SubscriptionBillingCycle billingCycle;
    private Instant startsAt;
    private Instant endsAt;
    private Instant currentPeriodStart;
    private Instant currentPeriodEnd;
    private Instant trialStart;
    private Instant trialEnd;
    private boolean cancelAtPeriodEnd;
    private Instant cancelledAt;
    private String suspensionReason;
    private Instant gracePeriodEnd;
    private Instant renewalAt;
    private int planVersion;
    private UUID planVersionId;
    private String currency;
    private String billingCountry;
    private String billingEmail;
    private PaymentProviderType paymentProvider;
    private String providerCustomerId;
    private String providerSubscriptionId;
    private String planCode;
    private String planName;
    private BigDecimal priceAmount;
    private String includedModulesSnapshotJson;
    private String limitsSnapshotJson;
    private String metadataJson;
    private boolean current;
    private boolean autoRenewalEnabled;
    private UUID createdBy;
    private UUID updatedBy;
    private long version;
    private Instant createdAt;
    private Instant updatedAt;

    private Subscription(UUID id, UUID tenantId, UUID planId, SubscriptionStatus status) {
        this.id = id;
        this.tenantId = tenantId;
        this.planId = planId;
        this.status = status;
        this.billingCycle = SubscriptionBillingCycle.MONTHLY;
        this.currency = "USD";
        this.paymentProvider = PaymentProviderType.MANUAL;
        this.planVersion = 1;
        this.includedModulesSnapshotJson = "[]";
        this.limitsSnapshotJson = "{}";
        this.metadataJson = "{}";
        this.current = true;
        this.autoRenewalEnabled = true;
        this.createdAt = Instant.now();
        this.updatedAt = this.createdAt;
    }

    public static Subscription createDraft(UUID id, UUID tenantId, UUID planId, String planCode,
                                           String planName, BigDecimal price, String currency,
                                           SubscriptionBillingCycle cycle, UUID createdBy) {
        Subscription sub = new Subscription(id, tenantId, planId, SubscriptionStatus.DRAFT);
        sub.planCode = planCode;
        sub.planName = planName;
        sub.priceAmount = price;
        sub.currency = currency;
        sub.billingCycle = cycle;
        sub.createdBy = createdBy;
        sub.updatedBy = createdBy;
        sub.startsAt = Instant.now();
        return sub;
    }

    public static Subscription reconstitute(UUID id, UUID tenantId, UUID planId,
                                            SubscriptionStatus status, SubscriptionBillingCycle billingCycle,
                                            Instant startsAt, Instant endsAt,
                                            Instant currentPeriodStart, Instant currentPeriodEnd,
                                            Instant trialStart, Instant trialEnd,
                                            boolean cancelAtPeriodEnd, Instant cancelledAt,
                                            String suspensionReason, Instant gracePeriodEnd,
                                            Instant renewalAt, int planVersion, UUID planVersionId,
                                            String currency, String billingCountry, String billingEmail,
                                            PaymentProviderType paymentProvider,
                                            String providerCustomerId, String providerSubscriptionId,
                                            String planCode, String planName, BigDecimal priceAmount,
                                            String includedModulesSnapshotJson, String limitsSnapshotJson,
                                            String metadataJson, boolean current, boolean autoRenewalEnabled,
                                            UUID createdBy, UUID updatedBy, long version,
                                            Instant createdAt, Instant updatedAt) {
        Subscription sub = new Subscription(id, tenantId, planId, status);
        sub.billingCycle = billingCycle;
        sub.startsAt = startsAt;
        sub.endsAt = endsAt;
        sub.currentPeriodStart = currentPeriodStart;
        sub.currentPeriodEnd = currentPeriodEnd;
        sub.trialStart = trialStart;
        sub.trialEnd = trialEnd;
        sub.cancelAtPeriodEnd = cancelAtPeriodEnd;
        sub.cancelledAt = cancelledAt;
        sub.suspensionReason = suspensionReason;
        sub.gracePeriodEnd = gracePeriodEnd;
        sub.renewalAt = renewalAt;
        sub.planVersion = planVersion;
        sub.planVersionId = planVersionId;
        sub.currency = currency;
        sub.billingCountry = billingCountry;
        sub.billingEmail = billingEmail;
        sub.paymentProvider = paymentProvider;
        sub.providerCustomerId = providerCustomerId;
        sub.providerSubscriptionId = providerSubscriptionId;
        sub.planCode = planCode;
        sub.planName = planName;
        sub.priceAmount = priceAmount;
        sub.includedModulesSnapshotJson = includedModulesSnapshotJson;
        sub.limitsSnapshotJson = limitsSnapshotJson;
        sub.metadataJson = metadataJson;
        sub.current = current;
        sub.autoRenewalEnabled = autoRenewalEnabled;
        sub.createdBy = createdBy;
        sub.updatedBy = updatedBy;
        sub.version = version;
        sub.createdAt = createdAt;
        sub.updatedAt = updatedAt;
        return sub;
    }

    public void startTrial(int trialDays) {
        assertStatus(SubscriptionStatus.DRAFT, SubscriptionStatus.PENDING_ACTIVATION);
        Instant now = Instant.now();
        this.status = SubscriptionStatus.TRIALING;
        this.startsAt = now;
        this.trialStart = now;
        this.trialEnd = now.plus(trialDays, ChronoUnit.DAYS);
        this.currentPeriodStart = now;
        this.currentPeriodEnd = trialEnd;
        this.renewalAt = trialEnd;
        touch();
    }

    public void activate() {
        if (status != SubscriptionStatus.TRIALING && status != SubscriptionStatus.DRAFT
                && status != SubscriptionStatus.PENDING_ACTIVATION && status != SubscriptionStatus.PAYMENT_FAILED) {
            throw DomainException.of("Cannot activate subscription from status " + status);
        }
        Instant now = Instant.now();
        this.status = SubscriptionStatus.ACTIVE;
        this.startsAt = startsAt != null ? startsAt : now;
        this.currentPeriodStart = now;
        this.currentPeriodEnd = computePeriodEnd(now);
        this.renewalAt = currentPeriodEnd;
        this.trialEnd = null;
        touch();
    }

    public void renew() {
        if (!status.allowsTenantAccess() && status != SubscriptionStatus.PAYMENT_FAILED) {
            throw DomainException.of("Cannot renew subscription in status " + status);
        }
        Instant now = Instant.now();
        this.status = SubscriptionStatus.ACTIVE;
        this.currentPeriodStart = now;
        this.currentPeriodEnd = computePeriodEnd(now);
        this.renewalAt = currentPeriodEnd;
        this.gracePeriodEnd = null;
        touch();
    }

    public void cancel(String reason, boolean immediate) {
        if (status.isTerminal()) {
            throw DomainException.of("Subscription already ended");
        }
        if (immediate) {
            this.status = SubscriptionStatus.CANCELLED;
            this.cancelledAt = Instant.now();
            this.current = false;
        } else {
            this.cancelAtPeriodEnd = true;
            this.status = SubscriptionStatus.CANCELLED;
            this.cancelledAt = Instant.now();
        }
        touch();
    }

    public void cancelAtPeriodEnd() {
        if (status.isTerminal()) {
            throw DomainException.of("Subscription already ended");
        }
        this.cancelAtPeriodEnd = true;
        touch();
    }

    public void suspend(String reason) {
        if (reason == null || reason.isBlank()) {
            throw DomainException.of("Suspension reason is required");
        }
        this.status = SubscriptionStatus.SUSPENDED;
        this.suspensionReason = reason.trim();
        touch();
    }

    public void resume() {
        assertStatus(SubscriptionStatus.SUSPENDED);
        this.status = SubscriptionStatus.ACTIVE;
        this.suspensionReason = null;
        touch();
    }

    public void markPastDue() {
        this.status = SubscriptionStatus.PAST_DUE;
        touch();
    }

    public void enterGracePeriod(int graceDays) {
        this.status = SubscriptionStatus.GRACE_PERIOD;
        this.gracePeriodEnd = Instant.now().plus(graceDays, ChronoUnit.DAYS);
        touch();
    }

    public void markPaymentFailed() {
        this.status = SubscriptionStatus.PAYMENT_FAILED;
        touch();
    }

    public void recoverPayment() {
        if (status == SubscriptionStatus.PAST_DUE || status == SubscriptionStatus.PAYMENT_FAILED
                || status == SubscriptionStatus.GRACE_PERIOD) {
            this.status = SubscriptionStatus.ACTIVE;
            this.gracePeriodEnd = null;
            touch();
        }
    }

    public void flagDispute() {
        this.status = SubscriptionStatus.SUSPENDED;
        this.suspensionReason = "Payment dispute";
        touch();
    }

    public void extendTrial(int extraDays) {
        if (trialEnd == null) {
            throw DomainException.of("Subscription has no trial period");
        }
        this.trialEnd = trialEnd.plus(extraDays, ChronoUnit.DAYS);
        this.currentPeriodEnd = trialEnd;
        this.renewalAt = trialEnd;
        touch();
    }

    public void expire() {
        this.status = SubscriptionStatus.EXPIRED;
        this.current = false;
        touch();
    }

    public void end() {
        this.status = SubscriptionStatus.ENDED;
        this.current = false;
        touch();
    }

    public void schedulePlanChange(UUID newPlanId) {
        this.status = SubscriptionStatus.PENDING_PLAN_CHANGE;
        this.planId = newPlanId;
        touch();
    }

    public void applyPlanSnapshot(UUID planVersionId, String planCode, String planName, int planVersion,
                                BigDecimal price, String modulesJson, String limitsJson) {
        this.planVersionId = planVersionId;
        this.planCode = planCode;
        this.planName = planName;
        this.planVersion = planVersion;
        this.priceAmount = price;
        this.includedModulesSnapshotJson = modulesJson;
        this.limitsSnapshotJson = limitsJson;
        if (status == SubscriptionStatus.PENDING_PLAN_CHANGE) {
            this.status = SubscriptionStatus.ACTIVE;
        }
        touch();
    }

    public boolean allowsAccess() {
        if (!current) {
            return false;
        }
        if (status.allowsTenantAccess()) {
            if (status == SubscriptionStatus.GRACE_PERIOD && gracePeriodEnd != null) {
                return gracePeriodEnd.isAfter(Instant.now());
            }
            if (currentPeriodEnd != null && status == SubscriptionStatus.ACTIVE) {
                return currentPeriodEnd.isAfter(Instant.now());
            }
            return true;
        }
        return status == SubscriptionStatus.PAST_DUE
                && gracePeriodEnd != null && gracePeriodEnd.isAfter(Instant.now());
    }

    private Instant computePeriodEnd(Instant from) {
        return switch (billingCycle) {
            case YEARLY -> from.plus(365, ChronoUnit.DAYS);
            case QUARTERLY -> from.plus(90, ChronoUnit.DAYS);
            case CUSTOM -> from.plus(30, ChronoUnit.DAYS);
            default -> from.plus(30, ChronoUnit.DAYS);
        };
    }

    private void assertStatus(SubscriptionStatus... allowed) {
        for (SubscriptionStatus s : allowed) {
            if (status == s) {
                return;
            }
        }
        throw DomainException.of("Invalid subscription status transition from " + status);
    }

    private void touch() {
        this.updatedAt = Instant.now();
    }

    public UUID getId() { return id; }
    public UUID getTenantId() { return tenantId; }
    public UUID getPlanId() { return planId; }
    public SubscriptionStatus getStatus() { return status; }
    public SubscriptionBillingCycle getBillingCycle() { return billingCycle; }
    public Instant getStartsAt() { return startsAt; }
    public Instant getEndsAt() { return endsAt; }
    public Instant getCurrentPeriodStart() { return currentPeriodStart; }
    public Instant getCurrentPeriodEnd() { return currentPeriodEnd; }
    public Instant getTrialStart() { return trialStart; }
    public Instant getTrialEnd() { return trialEnd; }
    public boolean isCancelAtPeriodEnd() { return cancelAtPeriodEnd; }
    public Instant getCancelledAt() { return cancelledAt; }
    public String getSuspensionReason() { return suspensionReason; }
    public Instant getGracePeriodEnd() { return gracePeriodEnd; }
    public Instant getRenewalAt() { return renewalAt; }
    public int getPlanVersion() { return planVersion; }
    public UUID getPlanVersionId() { return planVersionId; }
    public String getCurrency() { return currency; }
    public String getBillingCountry() { return billingCountry; }
    public String getBillingEmail() { return billingEmail; }
    public PaymentProviderType getPaymentProvider() { return paymentProvider; }
    public String getProviderCustomerId() { return providerCustomerId; }
    public String getProviderSubscriptionId() { return providerSubscriptionId; }
    public String getPlanCode() { return planCode; }
    public String getPlanName() { return planName; }
    public BigDecimal getPriceAmount() { return priceAmount; }
    public String getIncludedModulesSnapshotJson() { return includedModulesSnapshotJson; }
    public String getLimitsSnapshotJson() { return limitsSnapshotJson; }
    public String getMetadataJson() { return metadataJson; }
    public boolean isCurrent() { return current; }
    public boolean isAutoRenewalEnabled() { return autoRenewalEnabled; }
    public UUID getCreatedBy() { return createdBy; }
    public UUID getUpdatedBy() { return updatedBy; }
    public long getVersion() { return version; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }

    public boolean isActive() {
        return allowsAccess();
    }
}
