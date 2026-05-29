package com.yourcompany.erp.tenancy.resolver;

import com.yourcompany.erp.tenancy.context.TenantContext;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class CompositeTenantResolver {

    private final List<TenantResolver> resolvers;

    public Optional<TenantContext> resolve(HttpServletRequest request) {
        for (TenantResolver resolver : resolvers) {
            Optional<TenantContext> ctx = resolver.resolve(request);
            if (ctx.isPresent() && ctx.get().tenantId() != null) {
                return ctx;
            }
        }
        return Optional.empty();
    }
}
