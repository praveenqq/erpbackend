package com.yourcompany.erp.identity.application;

import com.yourcompany.erp.identity.infrastructure.persistence.RoleJpaEntity;
import com.yourcompany.erp.identity.infrastructure.persistence.RolePermissionJpaEntity;
import com.yourcompany.erp.identity.infrastructure.persistence.RolePermissionRepository;
import com.yourcompany.erp.identity.infrastructure.persistence.RoleRepository;
import com.yourcompany.erp.identity.infrastructure.persistence.PermissionJpaEntity;
import com.yourcompany.erp.identity.infrastructure.persistence.PermissionRepository;
import com.yourcompany.erp.identity.infrastructure.persistence.UserRoleJpaEntity;
import com.yourcompany.erp.identity.infrastructure.persistence.UserRoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserPermissionResolver {

    private final UserRoleRepository userRoleRepository;
    private final RoleRepository roleRepository;
    private final RolePermissionRepository rolePermissionRepository;
    private final PermissionRepository permissionRepository;

    @Transactional(readOnly = true)
    public ResolvedAccess resolve(UUID userId, UUID tenantId) {
        if (userId == null || tenantId == null) {
            return ResolvedAccess.empty();
        }
        Set<String> roleCodes = new LinkedHashSet<>();
        Set<String> permissions = new LinkedHashSet<>();
        List<UserRoleJpaEntity> userRoles = userRoleRepository.findByUserId(userId);
        for (UserRoleJpaEntity userRole : userRoles) {
            RoleJpaEntity role = roleRepository.findByIdAndTenantId(userRole.getRoleId(), tenantId).orElse(null);
            if (role == null) {
                continue;
            }
            roleCodes.add(role.getCode());
            for (RolePermissionJpaEntity link : rolePermissionRepository.findByRoleId(role.getId())) {
                permissionRepository.findById(link.getPermissionId())
                        .map(PermissionJpaEntity::getCode)
                        .ifPresent(permissions::add);
            }
        }
        permissions.addAll(roleCodes);
        return new ResolvedAccess(Set.copyOf(roleCodes), Set.copyOf(permissions));
    }

    public record ResolvedAccess(Set<String> roleCodes, Set<String> permissions) {
        public static ResolvedAccess empty() {
            return new ResolvedAccess(Set.of(), Set.of());
        }
    }
}
