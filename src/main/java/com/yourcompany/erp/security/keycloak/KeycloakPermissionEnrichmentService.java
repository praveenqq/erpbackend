package com.yourcompany.erp.security.keycloak;

import com.yourcompany.erp.identity.application.UserPermissionResolver;
import com.yourcompany.erp.identity.infrastructure.persistence.UserJpaEntity;
import com.yourcompany.erp.identity.infrastructure.persistence.UserRepository;
import com.yourcompany.erp.tenancy.application.TenantRlsSessionManager;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class KeycloakPermissionEnrichmentService {

    private final UserRepository userRepository;
    private final UserPermissionResolver permissionResolver;
    private final TenantRlsSessionManager rlsSessionManager;

    @Transactional(readOnly = true)
    public Optional<EnrichedAccess> resolve(String keycloakSubject, Jwt jwt) {
        if (!StringUtils.hasText(keycloakSubject)) {
            return Optional.empty();
        }
        rlsSessionManager.bypassRls();
        return userRepository.findByKeycloakSubject(keycloakSubject)
                .or(() -> {
                    String email = jwt.getClaimAsString("email");
                    if (!StringUtils.hasText(email)) {
                        return Optional.empty();
                    }
                    return userRepository.findFirstByEmailIgnoreCase(email);
                })
                .map(user -> {
            UUID tenantId = resolveTenantId(jwt, user);
            var access = permissionResolver.resolve(user.getId(), tenantId);
            return new EnrichedAccess(
                    user.getId(),
                    tenantId,
                    user.getEmail(),
                    List.copyOf(access.roleCodes()),
                    List.copyOf(access.permissions()));
        });
    }

    private UUID resolveTenantId(Jwt jwt, UserJpaEntity user) {
        String claimTenant = firstClaim(jwt, "tenant_id", "tenantId");
        if (StringUtils.hasText(claimTenant)) {
            return UUID.fromString(claimTenant);
        }
        return user.getTenantId();
    }

    private String firstClaim(Jwt jwt, String... keys) {
        for (String key : keys) {
            Object value = jwt.getClaim(key);
            if (value instanceof String s && StringUtils.hasText(s)) {
                return s;
            }
        }
        return null;
    }

    public record EnrichedAccess(
            UUID userId,
            UUID tenantId,
            String email,
            List<String> roles,
            List<String> permissions) {}
}
