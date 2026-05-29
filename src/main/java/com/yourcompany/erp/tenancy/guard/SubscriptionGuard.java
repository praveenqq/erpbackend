package com.yourcompany.erp.tenancy.guard;

import com.yourcompany.erp.common.exception.BusinessException;
import com.yourcompany.erp.platform.subscriptions.application.SubscriptionAccessPolicy;
import com.yourcompany.erp.tenancy.context.TenantContextHolder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SubscriptionGuard {

    private final SubscriptionAccessPolicy subscriptionAccessPolicy;

    public void assertActiveSubscription() {
        var tenantId = TenantContextHolder.tenantId();
        if (tenantId == null) {
            throw new BusinessException("SUBSCRIPTION_INACTIVE", "Tenant subscription is not active");
        }
        subscriptionAccessPolicy.assertAllowsTenantAccess(tenantId);
    }
}
