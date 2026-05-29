package com.yourcompany.erp.platform.tenants.application.policy;

import com.yourcompany.erp.common.exception.BusinessException;
import com.yourcompany.erp.platform.tenants.domain.TenantStatus;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Set;

@Component
public class TenantLifecyclePolicy {

    private static final Map<TenantStatus, Set<TenantStatus>> ALLOWED = Map.of(
            TenantStatus.PENDING, Set.of(TenantStatus.PROVISIONING),
            TenantStatus.PROVISIONING, Set.of(TenantStatus.ACTIVE),
            TenantStatus.ACTIVE, Set.of(TenantStatus.SUSPENDED, TenantStatus.CANCELLED),
            TenantStatus.SUSPENDED, Set.of(TenantStatus.ACTIVE, TenantStatus.CANCELLED),
            TenantStatus.CANCELLED, Set.of(TenantStatus.ARCHIVED),
            TenantStatus.ARCHIVED, Set.of());

    public void assertTransition(TenantStatus from, TenantStatus to) {
        Set<TenantStatus> allowed = ALLOWED.getOrDefault(from, Set.of());
        if (!allowed.contains(to)) {
            throw new BusinessException("TENANT_STATUS_TRANSITION_INVALID",
                    "Transition from " + from + " to " + to + " is not allowed");
        }
    }
}
