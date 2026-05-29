package com.yourcompany.erp.tenancy.resolver;

import com.yourcompany.erp.tenancy.context.TenantContext;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
@ConditionalOnProperty(name = "erp.tenancy.allow-header-resolver", havingValue = "true")
public class HeaderTenantResolver implements TenantResolver {

    @Value("${erp.tenancy.header-name:X-Tenant-Id}")
    private String headerName;

    @Override
    public Optional<TenantContext> resolve(HttpServletRequest request) {
        String header = request.getHeader(headerName);
        if (header == null || header.isBlank()) {
            return Optional.empty();
        }
        return Optional.of(TenantContext.of(UUID.fromString(header.trim())));
    }
}
