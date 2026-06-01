package com.yourcompany.erp.security.currentuser;

import com.yourcompany.erp.security.jwt.JwtClaimsExtractor;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class CurrentUserProvider {

    private final JwtClaimsExtractor jwtClaimsExtractor;

    public Optional<CurrentUser> getCurrentUser() {
        var attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attrs == null) {
            return Optional.empty();
        }
        HttpServletRequest request = attrs.getRequest();
        return jwtClaimsExtractor.extractUserId(request).map(userId -> {
            UUID tenantId = jwtClaimsExtractor.extractTenantId(request).orElse(null);
            UUID companyId = jwtClaimsExtractor.extractCompanyId(request).orElse(null);
            @SuppressWarnings("unchecked")
            List<String> permissions = jwtClaimsExtractor.extractClaims(request)
                    .map(c -> c.get("permissions", List.class))
                    .orElse(Collections.emptyList());
            @SuppressWarnings("unchecked")
            List<String> roles = jwtClaimsExtractor.extractClaims(request)
                    .map(c -> c.get("roles", List.class))
                    .orElse(Collections.emptyList());
            Set<String> permSet = permissions.stream().collect(Collectors.toSet());
            Set<String> roleSet = roles.stream().collect(Collectors.toSet());
            return new CurrentUser(userId, tenantId, companyId, permSet, roleSet);
        });
    }

    public UUID requireUserId() {
        return getCurrentUser()
                .map(CurrentUser::userId)
                .orElseThrow(() -> new IllegalStateException("No authenticated user"));
    }
}
