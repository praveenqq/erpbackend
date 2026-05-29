package com.yourcompany.erp.platform.tenants.application.policy;

import com.yourcompany.erp.common.exception.BusinessException;
import com.yourcompany.erp.platform.subscriptions.application.SubscriptionService;
import com.yourcompany.erp.platform.subscriptions.domain.Subscription;
import com.yourcompany.erp.platform.subscriptions.domain.SubscriptionStatus;
import com.yourcompany.erp.platform.tenants.domain.Tenant;
import com.yourcompany.erp.platform.tenants.domain.TenantType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
@RequiredArgsConstructor
public class TenantSubscriptionPolicy {

    private final SubscriptionService subscriptionService;
    private final TenantGracePeriodPolicy gracePeriodPolicy;

    public void assertSubscriptionAllowsAccess(Tenant tenant) {
        if (tenant.getType() == TenantType.INTERNAL || tenant.getType() == TenantType.SANDBOX) {
            return;
        }
        Subscription subscription = subscriptionService.getCurrent(tenant.getId());
        if (subscription == null) {
            if (tenant.getType() == TenantType.TRIAL && isTrialActive(tenant)) {
                return;
            }
            throw new BusinessException("TENANT_NO_SUBSCRIPTION", "No active subscription for tenant");
        }
        if (subscription.allowsAccess()) {
            return;
        }
        if (subscription.getStatus() == SubscriptionStatus.EXPIRED
                && gracePeriodPolicy.isInGracePeriod(subscription)) {
            return;
        }
        throw new BusinessException("TENANT_SUBSCRIPTION_INACTIVE",
                "Subscription does not allow access (status=" + subscription.getStatus() + ")");
    }

    private boolean isTrialActive(Tenant tenant) {
        Instant ends = tenant.getTrialEndsAt();
        return ends == null || ends.isAfter(Instant.now());
    }
}
