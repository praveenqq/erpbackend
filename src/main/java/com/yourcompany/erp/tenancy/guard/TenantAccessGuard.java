package com.yourcompany.erp.tenancy.guard;

import com.yourcompany.erp.common.exception.BusinessException;
import com.yourcompany.erp.tenancy.context.TenantContextHolder;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class TenantAccessGuard {

    public UUID requireTenantId() {
        UUID tenantId = TenantContextHolder.tenantId();
        if (tenantId == null) {
            throw new BusinessException("TENANT_REQUIRED", "Tenant context is required for this operation");
        }
        return tenantId;
    }

    public void assertSameTenant(UUID resourceTenantId) {
        UUID current = requireTenantId();
        if (!current.equals(resourceTenantId)) {
            throw new BusinessException("TENANT_MISMATCH", "Access denied for this tenant");
        }
    }
}
