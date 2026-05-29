package com.yourcompany.erp.platform.tenants.application.policy;

import com.yourcompany.erp.common.exception.BusinessException;
import com.yourcompany.erp.platform.tenants.domain.Tenant;
import com.yourcompany.erp.platform.tenants.domain.TenantStatus;
import org.springframework.stereotype.Component;

@Component
public class TenantAccessPolicy {

    public void assertBusinessAccess(Tenant tenant) {
        if (tenant.getDeletedAt() != null) {
            throw new BusinessException("TENANT_DELETED", "Tenant has been deleted");
        }
        if (tenant.getStatus() == TenantStatus.SUSPENDED) {
            throw new BusinessException("TENANT_SUSPENDED", "Tenant is suspended");
        }
        if (tenant.getStatus() == TenantStatus.CANCELLED) {
            throw new BusinessException("TENANT_CANCELLED", "Tenant is cancelled");
        }
        if (tenant.getStatus() == TenantStatus.ARCHIVED) {
            throw new BusinessException("TENANT_ARCHIVED", "Tenant is archived");
        }
        if (tenant.getStatus() != TenantStatus.ACTIVE) {
            throw new BusinessException("TENANT_NOT_ACTIVE",
                    "Tenant must be active for business operations (status=" + tenant.getStatus() + ")");
        }
    }

    public void assertReadAccess(Tenant tenant) {
        if (tenant.getDeletedAt() != null) {
            throw new BusinessException("TENANT_DELETED", "Tenant has been deleted");
        }
        if (tenant.getStatus() == TenantStatus.CANCELLED) {
            throw new BusinessException("TENANT_CANCELLED", "Tenant is cancelled");
        }
    }
}
