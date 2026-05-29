package com.yourcompany.erp.tenancy.filter;

import com.yourcompany.erp.tenancy.application.TenantContextEnrichmentService;
import com.yourcompany.erp.tenancy.application.TenantRlsSessionManager;
import com.yourcompany.erp.tenancy.context.TenantContext;
import com.yourcompany.erp.tenancy.context.TenantContextHolder;
import com.yourcompany.erp.tenancy.resolver.CompositeTenantResolver;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 20)
@RequiredArgsConstructor
public class TenantContextFilter extends OncePerRequestFilter {

    private final CompositeTenantResolver tenantResolver;
    private final TenantContextEnrichmentService enrichmentService;
    private final TenantRlsSessionManager rlsSessionManager;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        try {
            tenantResolver.resolve(request)
                    .map(ctx -> enrichmentService.enrich(ctx, request))
                    .ifPresent(ctx -> {
                        TenantContextHolder.set(ctx);
                        rlsSessionManager.applyTenant(ctx.tenantId(), ctx.superAdminMode());
                    });
            filterChain.doFilter(request, response);
        } finally {
            rlsSessionManager.clear();
            TenantContextHolder.clear();
        }
    }
}
