package com.yourcompany.erp.tenancy.guard;

import com.yourcompany.erp.platform.tenants.application.policy.TenantAccessPolicy;
import com.yourcompany.erp.platform.tenants.internal.TenantInternalApi;
import com.yourcompany.erp.tenancy.context.TenantContextHolder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class TenantOperationalGuard {

    private final TenantInternalApi tenantInternalApi;
    private final TenantAccessPolicy tenantAccessPolicy;
    private final SubscriptionGuard subscriptionGuard;

    public void assertTenantOperational() {
        UUID tenantId = TenantContextHolder.tenantId();
        if (tenantId == null) {
            return;
        }
        var tenant = tenantInternalApi.getById(tenantId);
        tenantAccessPolicy.assertBusinessAccess(tenant);
        subscriptionGuard.assertActiveSubscription();
    }
}
