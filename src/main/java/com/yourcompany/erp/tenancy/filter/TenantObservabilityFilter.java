package com.yourcompany.erp.tenancy.filter;

import com.yourcompany.erp.platform.tenants.internal.TenantInternalApi;
import com.yourcompany.erp.tenancy.context.TenantContextHolder;
import jakarta.servlet.FilterChain;
import lombok.RequiredArgsConstructor;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 25)
@RequiredArgsConstructor
public class TenantObservabilityFilter extends OncePerRequestFilter {

    private final TenantInternalApi tenantInternalApi;

    private static final String MDC_TENANT_ID = "tenant_id";
    private static final String MDC_CORRELATION_ID = "correlation_id";

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        try {
            UUID tenantId = TenantContextHolder.tenantId();
            if (tenantId != null) {
                MDC.put(MDC_TENANT_ID, tenantId.toString());
            }
            String correlationId = request.getHeader("X-Correlation-Id");
            if (correlationId != null && !correlationId.isBlank()) {
                MDC.put(MDC_CORRELATION_ID, correlationId);
            }
            filterChain.doFilter(request, response);
            UUID tenantIdAfter = TenantContextHolder.tenantId();
            if (tenantIdAfter != null) {
                tenantInternalApi.recordTenantRequest(tenantIdAfter, response.getStatus());
            }
        } finally {
            MDC.remove(MDC_TENANT_ID);
            MDC.remove(MDC_CORRELATION_ID);
        }
    }
}
