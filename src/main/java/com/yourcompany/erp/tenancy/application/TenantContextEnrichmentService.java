package com.yourcompany.erp.tenancy.application;

import com.yourcompany.erp.security.currentuser.CurrentUserProvider;
import com.yourcompany.erp.tenancy.context.TenantContext;
import com.yourcompany.erp.tenancy.context.TenantContextHolder;
import jakarta.servlet.http.HttpServletRequest;
import com.yourcompany.erp.security.config.DevSecurityProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class TenantContextEnrichmentService {

    private final TenantMembershipService membershipService;
    private final CurrentUserProvider currentUserProvider;
    private final DevSecurityProperties devSecurityProperties;

    public TenantContext enrich(TenantContext resolved, HttpServletRequest request) {
        if (resolved == null || resolved.tenantId() == null) {
            return resolved;
        }
        String correlationId = request.getHeader("X-Correlation-Id");
        TenantContext ctx = correlationId != null && !correlationId.isBlank()
                ? resolved.withCorrelationId(correlationId)
                : resolved;

        if (isSystemRoute(request)) {
            return ctx.asSuperAdminMode();
        }

        return currentUserProvider.getCurrentUser()
                .map(user -> {
                    if (!(devSecurityProperties.isEnabled() && devSecurityProperties.isBypassMembership())) {
                        membershipService.assertMembership(user.userId(), ctx.tenantId());
                    }
                    UUID companyId = user.companyId() != null ? user.companyId() : ctx.companyId();
                    return new TenantContext(
                            ctx.tenantId(),
                            companyId,
                            user.userId(),
                            ctx.subdomain(),
                            false,
                            ctx.correlationId(),
                            membershipService.loadBranchScopes(user.userId(), ctx.tenantId()),
                            membershipService.loadDepartmentScopes(user.userId(), ctx.tenantId()));
                })
                .orElse(ctx);
    }

    public void validateCurrentContextMembership() {
        if (devSecurityProperties.isEnabled() && devSecurityProperties.isBypassMembership()) {
            return;
        }
        TenantContext ctx = TenantContextHolder.get();
        if (ctx == null || ctx.tenantId() == null || ctx.superAdminMode()) {
            return;
        }
        UUID userId = ctx.userId();
        if (userId != null) {
            membershipService.assertMembership(userId, ctx.tenantId());
        }
    }

    private boolean isSystemRoute(HttpServletRequest request) {
        String path = request.getServletPath();
        if (path == null || path.isBlank()) {
            path = request.getRequestURI();
        }
        return path.startsWith("/v1/super-admin")
                || path.startsWith("/v1/superadmin")
                || path.startsWith("/v1/platform/tenants");
    }
}
