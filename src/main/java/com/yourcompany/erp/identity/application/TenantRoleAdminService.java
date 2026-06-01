package com.yourcompany.erp.identity.application;

import com.yourcompany.erp.common.exception.BusinessException;
import com.yourcompany.erp.common.exception.ResourceNotFoundException;
import com.yourcompany.erp.identity.api.dto.CreateRoleRequest;
import com.yourcompany.erp.identity.api.dto.PermissionResponse;
import com.yourcompany.erp.identity.api.dto.RoleDetailResponse;
import com.yourcompany.erp.identity.api.dto.RoleResponse;
import com.yourcompany.erp.identity.api.dto.UpdateRolePermissionsRequest;
import com.yourcompany.erp.identity.infrastructure.persistence.PermissionJpaEntity;
import com.yourcompany.erp.identity.infrastructure.persistence.PermissionRepository;
import com.yourcompany.erp.identity.infrastructure.persistence.RoleJpaEntity;
import com.yourcompany.erp.identity.infrastructure.persistence.RolePermissionJpaEntity;
import com.yourcompany.erp.identity.infrastructure.persistence.RolePermissionRepository;
import com.yourcompany.erp.identity.infrastructure.persistence.RoleRepository;
import com.yourcompany.erp.platform.audit.application.TenantLifecycleAuditHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TenantRoleAdminService {

    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;
    private final RolePermissionRepository rolePermissionRepository;
    private final TenantLifecycleAuditHandler auditHandler;

    @Transactional(readOnly = true)
    public List<RoleResponse> list(UUID tenantId) {
        return roleRepository.findByTenantIdOrderByNameAsc(tenantId).stream()
                .map(RoleResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public RoleDetailResponse getDetail(UUID tenantId, UUID roleId) {
        RoleJpaEntity role = requireRole(tenantId, roleId);
        List<String> permissionCodes = rolePermissionRepository.findByRoleId(roleId).stream()
                .map(RolePermissionJpaEntity::getPermissionId)
                .map(id -> permissionRepository.findById(id).map(PermissionJpaEntity::getCode).orElse(null))
                .filter(code -> code != null)
                .toList();
        return RoleDetailResponse.builder()
                .role(RoleResponse.from(role))
                .permissionCodes(permissionCodes)
                .build();
    }

    @Transactional(readOnly = true)
    public List<PermissionResponse> listPermissions() {
        return permissionRepository.findAllByOrderByCodeAsc().stream()
                .map(PermissionResponse::from)
                .toList();
    }

    @Transactional
    public RoleDetailResponse create(UUID tenantId, CreateRoleRequest request, UUID actorId) {
        if (roleRepository.findByTenantIdAndCode(tenantId, request.getCode()).isPresent()) {
            throw new BusinessException("ROLE_CODE_EXISTS", "Role code already exists for this tenant");
        }
        RoleJpaEntity role = new RoleJpaEntity();
        role.setTenantId(tenantId);
        role.setCode(request.getCode().trim().toUpperCase());
        role.setName(request.getName().trim());
        role = roleRepository.save(role);
        replacePermissions(role.getId(), request.getPermissionCodes());
        auditHandler.record(tenantId, actorId, "ROLE_CREATED", role.getCode(), null);
        return getDetail(tenantId, role.getId());
    }

    @Transactional
    public RoleDetailResponse updatePermissions(UUID tenantId, UUID roleId,
                                                UpdateRolePermissionsRequest request, UUID actorId) {
        RoleJpaEntity role = requireRole(tenantId, roleId);
        replacePermissions(roleId, request.getPermissionCodes());
        auditHandler.record(tenantId, actorId, "ROLE_PERMISSIONS_UPDATED", role.getCode(), null);
        return getDetail(tenantId, roleId);
    }

    private void replacePermissions(UUID roleId, List<String> permissionCodes) {
        rolePermissionRepository.deleteByRoleId(roleId);
        if (permissionCodes == null) {
            return;
        }
        for (String code : permissionCodes) {
            PermissionJpaEntity permission = permissionRepository.findByCode(code)
                    .orElseThrow(() -> new ResourceNotFoundException("Permission", code));
            RolePermissionJpaEntity link = new RolePermissionJpaEntity();
            link.setRoleId(roleId);
            link.setPermissionId(permission.getId());
            rolePermissionRepository.save(link);
        }
    }

    private RoleJpaEntity requireRole(UUID tenantId, UUID roleId) {
        return roleRepository.findByIdAndTenantId(roleId, tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Role", roleId));
    }
}
