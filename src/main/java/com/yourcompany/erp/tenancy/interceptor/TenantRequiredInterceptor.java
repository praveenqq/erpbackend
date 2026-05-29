package com.yourcompany.erp.tenancy.interceptor;

import com.yourcompany.erp.common.exception.BusinessException;
import com.yourcompany.erp.tenancy.annotation.TenantRequired;
import com.yourcompany.erp.tenancy.context.TenantContextHolder;
import com.yourcompany.erp.tenancy.application.TenantContextEnrichmentService;
import com.yourcompany.erp.tenancy.guard.TenantOperationalGuard;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
@RequiredArgsConstructor
public class TenantRequiredInterceptor implements HandlerInterceptor {

    private final TenantOperationalGuard tenantOperationalGuard;
    private final TenantContextEnrichmentService enrichmentService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if (!(handler instanceof HandlerMethod handlerMethod)) {
            return true;
        }
        if (!requiresTenant(handlerMethod)) {
            return true;
        }
        if (TenantContextHolder.tenantId() == null) {
            throw new BusinessException("TENANT_REQUIRED", "Tenant context is required for this operation");
        }
        tenantOperationalGuard.assertTenantOperational();
        enrichmentService.validateCurrentContextMembership();
        return true;
    }

    private boolean requiresTenant(HandlerMethod handlerMethod) {
        return handlerMethod.getMethodAnnotation(TenantRequired.class) != null
                || handlerMethod.getBeanType().isAnnotationPresent(TenantRequired.class);
    }
}
