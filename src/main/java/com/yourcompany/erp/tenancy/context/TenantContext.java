package com.yourcompany.erp.tenancy.context;

import java.util.Set;
import java.util.UUID;

public record TenantContext(
        UUID tenantId,
        UUID companyId,
        UUID userId,
        String subdomain,
        boolean superAdminMode,
        String correlationId,
        Set<UUID> branchScopeIds,
        Set<UUID> departmentScopeIds) {

    public static TenantContext of(UUID tenantId) {
        return new TenantContext(tenantId, null, null, null, false, null, Set.of(), Set.of());
    }

    public static TenantContext withCompany(UUID tenantId, UUID companyId) {
        return new TenantContext(tenantId, companyId, null, null, false, null, Set.of(), Set.of());
    }

    public TenantContext withUser(UUID userId) {
        return new TenantContext(tenantId, companyId, userId, subdomain, superAdminMode,
                correlationId, branchScopeIds, departmentScopeIds);
    }

    public TenantContext withScopes(Set<UUID> branches, Set<UUID> departments) {
        return new TenantContext(tenantId, companyId, userId, subdomain, superAdminMode,
                correlationId, branches != null ? Set.copyOf(branches) : Set.of(),
                departments != null ? Set.copyOf(departments) : Set.of());
    }

    public TenantContext withCorrelationId(String correlationId) {
        return new TenantContext(tenantId, companyId, userId, subdomain, superAdminMode,
                correlationId, branchScopeIds, departmentScopeIds);
    }

    public TenantContext asSuperAdminMode() {
        return new TenantContext(tenantId, companyId, userId, subdomain, true,
                correlationId, branchScopeIds, departmentScopeIds);
    }
}
