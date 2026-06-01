package com.yourcompany.erp.tenancy.guard;

import com.yourcompany.erp.platform.tenants.application.policy.TenantAccessPolicy;
import com.yourcompany.erp.platform.tenants.application.policy.TenantSubscriptionPolicy;
import com.yourcompany.erp.platform.tenants.internal.TenantInternalApi;
import com.yourcompany.erp.tenancy.context.TenantContextHolder;
import com.yourcompany.erp.security.config.DevSecurityProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class TenantOperationalGuard {

    private final TenantInternalApi tenantInternalApi;
    private final TenantAccessPolicy tenantAccessPolicy;
    private final TenantSubscriptionPolicy tenantSubscriptionPolicy;
    private final DevSecurityProperties devSecurityProperties;

    public void assertTenantOperational() {
        if (devSecurityProperties.isEnabled() && devSecurityProperties.isBypassOperationalGuard()) {
            return;
        }
        UUID tenantId = TenantContextHolder.tenantId();
        if (tenantId == null) {
            return;
        }
        if (TenantContextHolder.get() != null && TenantContextHolder.get().superAdminMode()) {
            return;
        }
        var tenant = tenantInternalApi.getById(tenantId);
        tenantAccessPolicy.assertBusinessAccess(tenant);
        tenantSubscriptionPolicy.assertSubscriptionAllowsAccess(tenant);
    }
}
