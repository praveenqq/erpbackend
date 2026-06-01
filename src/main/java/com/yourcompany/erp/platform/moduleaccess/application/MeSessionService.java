package com.yourcompany.erp.platform.moduleaccess.application;

import com.yourcompany.erp.common.exception.BusinessException;
import com.yourcompany.erp.identity.application.UserPermissionResolver;
import com.yourcompany.erp.identity.infrastructure.persistence.UserJpaEntity;
import com.yourcompany.erp.identity.infrastructure.persistence.UserRepository;
import com.yourcompany.erp.platform.moduleaccess.api.dto.MeProfileResponse;
import com.yourcompany.erp.tenancy.application.TenantRlsSessionManager;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MeSessionService {

    private final UserRepository userRepository;
    private final UserPermissionResolver userPermissionResolver;
    private final TenantRlsSessionManager rlsSessionManager;

    @Transactional(readOnly = true)
    public MeProfileResponse buildSession() {
        rlsSessionManager.bypassRls();
        UserJpaEntity user = resolveUser();
        UUID tenantId = user.getTenantId();
        var access = userPermissionResolver.resolve(user.getId(), tenantId);
        return MeProfileResponse.builder()
                .userId(user.getId())
                .tenantId(tenantId)
                .companyId(null)
                .permissions(access.permissions())
                .roles(access.roleCodes())
                .build();
    }

    private UserJpaEntity resolveUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            throw new BusinessException("UNAUTHORIZED", "Authentication required");
        }
        if (auth.getPrincipal() instanceof UUID userId) {
            return userRepository.findById(userId)
                    .orElseThrow(() -> new BusinessException("USER_NOT_FOUND", "User not found"));
        }
        if (auth instanceof JwtAuthenticationToken jwtAuth) {
            String subject = jwtAuth.getToken().getSubject();
            if (StringUtils.hasText(subject)) {
                var bySubject = userRepository.findByKeycloakSubject(subject);
                if (bySubject.isPresent()) {
                    return bySubject.get();
                }
            }
            String email = jwtAuth.getToken().getClaimAsString("email");
            if (StringUtils.hasText(email)) {
                var byEmail = userRepository.findFirstByEmailIgnoreCase(email);
                if (byEmail.isPresent()) {
                    return byEmail.get();
                }
            }
            throw new BusinessException("USER_NOT_FOUND",
                    "No ERP user linked to this identity. Contact your administrator.");
        }
        throw new BusinessException("UNAUTHORIZED", "Unsupported authentication type");
    }
}
