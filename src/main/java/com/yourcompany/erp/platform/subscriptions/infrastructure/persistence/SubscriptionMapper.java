package com.yourcompany.erp.platform.subscriptions.infrastructure.persistence;

import com.yourcompany.erp.platform.subscriptions.domain.Subscription;
import org.springframework.stereotype.Component;

@Component
public class SubscriptionMapper {

    public Subscription toDomain(SubscriptionJpaEntity e) {
        return Subscription.reconstitute(
                e.getId(), e.getTenantId(), e.getPlanId(), e.getStatus(), e.getBillingCycle(),
                e.getStartsAt(), e.getEndsAt(), e.getCurrentPeriodStart(), e.getCurrentPeriodEnd(),
                e.getTrialStart(), e.getTrialEnd(), e.isCancelAtPeriodEnd(), e.getCancelledAt(),
                e.getSuspensionReason(), e.getGracePeriodEnd(), e.getRenewalAt(), e.getPlanVersion(),
                e.getPlanVersionId(),
                e.getCurrency(), e.getBillingCountry(), e.getBillingEmail(), e.getPaymentProvider(),
                e.getProviderCustomerId(), e.getProviderSubscriptionId(),
                e.getPlanCode(), e.getPlanName(), e.getPriceAmount(),
                e.getIncludedModulesSnapshot(), e.getLimitsSnapshot(), e.getMetadata(),
                e.isCurrent(), e.isAutoRenewalEnabled(),
                e.getCreatedBy(), e.getUpdatedBy(), e.getVersion(),
                e.getCreatedAt(), e.getUpdatedAt());
    }

    public void applyToEntity(Subscription sub, SubscriptionJpaEntity e) {
        e.setTenantId(sub.getTenantId());
        e.setPlanId(sub.getPlanId());
        e.setStatus(sub.getStatus());
        e.setBillingCycle(sub.getBillingCycle());
        e.setStartsAt(sub.getStartsAt());
        e.setEndsAt(sub.getEndsAt());
        e.setCurrentPeriodStart(sub.getCurrentPeriodStart());
        e.setCurrentPeriodEnd(sub.getCurrentPeriodEnd());
        e.setTrialStart(sub.getTrialStart());
        e.setTrialEnd(sub.getTrialEnd());
        e.setCancelAtPeriodEnd(sub.isCancelAtPeriodEnd());
        e.setCancelledAt(sub.getCancelledAt());
        e.setSuspensionReason(sub.getSuspensionReason());
        e.setGracePeriodEnd(sub.getGracePeriodEnd());
        e.setRenewalAt(sub.getRenewalAt());
        e.setPlanVersion(sub.getPlanVersion());
        e.setPlanVersionId(sub.getPlanVersionId());
        e.setCurrency(sub.getCurrency());
        e.setBillingCountry(sub.getBillingCountry());
        e.setBillingEmail(sub.getBillingEmail());
        e.setPaymentProvider(sub.getPaymentProvider());
        e.setProviderCustomerId(sub.getProviderCustomerId());
        e.setProviderSubscriptionId(sub.getProviderSubscriptionId());
        e.setPlanCode(sub.getPlanCode());
        e.setPlanName(sub.getPlanName());
        e.setPriceAmount(sub.getPriceAmount());
        e.setIncludedModulesSnapshot(sub.getIncludedModulesSnapshotJson());
        e.setLimitsSnapshot(sub.getLimitsSnapshotJson());
        e.setMetadata(sub.getMetadataJson());
        e.setCurrent(sub.isCurrent());
        e.setAutoRenewalEnabled(sub.isAutoRenewalEnabled());
        e.setCreatedBy(sub.getCreatedBy());
        e.setUpdatedBy(sub.getUpdatedBy());
        e.setUpdatedAt(sub.getUpdatedAt());
    }

    public SubscriptionJpaEntity toNewEntity(Subscription sub) {
        SubscriptionJpaEntity e = new SubscriptionJpaEntity();
        e.setId(sub.getId());
        e.setCreatedAt(sub.getCreatedAt());
        applyToEntity(sub, e);
        return e;
    }
}
