package com.yourcompany.erp.tenancy.resolver;

import com.yourcompany.erp.tenancy.context.TenantContext;
import com.yourcompany.erp.platform.tenants.internal.TenantInternalApi;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@ConditionalOnProperty(name = "erp.tenancy.subdomain-enabled", havingValue = "true")
@RequiredArgsConstructor
public class SubdomainTenantResolver implements TenantResolver {

    private final TenantInternalApi tenantInternalApi;

    @Override
    public Optional<TenantContext> resolve(HttpServletRequest request) {
        String host = request.getServerName();
        if (host == null || !host.contains(".")) {
            return Optional.empty();
        }
        String subdomain = host.substring(0, host.indexOf('.'));
        return tenantInternalApi.lookupBySlug(subdomain)
                .map(t -> new TenantContext(t.getId(), null, null, subdomain, false, null,
                        java.util.Set.of(), java.util.Set.of()));
    }
}
