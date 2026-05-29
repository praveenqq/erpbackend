package com.yourcompany.erp.tenancy.resolver;

import com.yourcompany.erp.security.jwt.JwtClaimsExtractor;
import com.yourcompany.erp.tenancy.context.TenantContext;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class JwtTenantResolver implements TenantResolver {

    private final JwtClaimsExtractor jwtClaimsExtractor;

    @Override
    public Optional<TenantContext> resolve(HttpServletRequest request) {
        return jwtClaimsExtractor.extractTenantId(request)
                .map(tenantId -> {
                    UUID companyId = jwtClaimsExtractor.extractCompanyId(request).orElse(null);
                    UUID userId = jwtClaimsExtractor.extractUserId(request).orElse(null);
                    TenantContext ctx = TenantContext.withCompany(tenantId, companyId);
                    return userId != null ? ctx.withUser(userId) : ctx;
                });
    }
}
