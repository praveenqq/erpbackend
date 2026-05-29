package com.yourcompany.erp.tenancy.interceptor;

import com.yourcompany.erp.common.exception.BusinessException;
import com.yourcompany.erp.security.permission.PermissionCode;
import com.yourcompany.erp.tenancy.annotation.SystemOnly;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class SystemOnlyInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if (!(handler instanceof HandlerMethod handlerMethod)) {
            return true;
        }
        if (!isSystemOnly(handlerMethod)) {
            return true;
        }
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            throw new BusinessException("UNAUTHORIZED", "Authentication required");
        }
        boolean isSuperAdmin = auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(a -> PermissionCode.SUPER_ADMIN_ACCESS.equals(a)
                        || a.startsWith("SUPER_ADMIN_"));
        if (!isSuperAdmin) {
            throw new BusinessException("FORBIDDEN", "Super admin access required");
        }
        return true;
    }

    private boolean isSystemOnly(HandlerMethod handlerMethod) {
        return handlerMethod.getMethodAnnotation(SystemOnly.class) != null
                || handlerMethod.getBeanType().isAnnotationPresent(SystemOnly.class);
    }
}
