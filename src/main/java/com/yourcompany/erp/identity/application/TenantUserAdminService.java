package com.yourcompany.erp.identity.application;

import com.yourcompany.erp.common.exception.BusinessException;
import com.yourcompany.erp.common.exception.ResourceNotFoundException;
import com.yourcompany.erp.common.pagination.PageResponse;
import com.yourcompany.erp.identity.api.dto.CreateUserRequest;
import com.yourcompany.erp.identity.api.dto.UpdateUserAccessRequest;
import com.yourcompany.erp.identity.api.dto.UserDetailResponse;
import com.yourcompany.erp.identity.api.dto.UserResponse;
import com.yourcompany.erp.identity.infrastructure.persistence.RoleJpaEntity;
import com.yourcompany.erp.identity.infrastructure.persistence.RoleRepository;
import com.yourcompany.erp.identity.infrastructure.persistence.UserJpaEntity;
import com.yourcompany.erp.identity.infrastructure.persistence.UserRepository;
import com.yourcompany.erp.identity.infrastructure.persistence.UserRoleJpaEntity;
import com.yourcompany.erp.identity.infrastructure.persistence.UserRoleRepository;
import com.yourcompany.erp.platform.audit.application.TenantLifecycleAuditHandler;
import com.yourcompany.erp.tenancy.application.TenantMembershipService;
import com.yourcompany.erp.tenancy.infrastructure.persistence.UserCompanyMembershipJpaEntity;
import com.yourcompany.erp.tenancy.infrastructure.persistence.UserCompanyMembershipRepository;
import com.yourcompany.erp.tenancy.infrastructure.persistence.UserTenantMembershipJpaEntity;
import com.yourcompany.erp.tenancy.infrastructure.persistence.UserTenantMembershipRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TenantUserAdminService {

    private static final String ACTIVE = "ACTIVE";
    private static final String INACTIVE = "INACTIVE";

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserRoleRepository userRoleRepository;
    private final UserTenantMembershipRepository tenantMembershipRepository;
    private final UserCompanyMembershipRepository companyMembershipRepository;
    private final TenantMembershipService tenantMembershipService;
    private final TenantLifecycleAuditHandler auditHandler;

    @Transactional(readOnly = true)
    public PageResponse<UserResponse> list(UUID tenantId, String q, Pageable pageable) {
        Page<UserJpaEntity> page = q == null || q.isBlank()
                ? userRepository.findByTenantId(tenantId, pageable)
                : userRepository.search(tenantId, q.trim(), pageable);
        return new PageResponse<>(
                page.getContent().stream().map(UserResponse::from).toList(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages());
    }

    @Transactional(readOnly = true)
    public UserDetailResponse getDetail(UUID tenantId, UUID userId) {
        UserJpaEntity user = requireUser(tenantId, userId);
        List<String> roleCodes = userRoleRepository.findByUserId(userId).stream()
                .map(UserRoleJpaEntity::getRoleId)
                .map(roleId -> roleRepository.findByIdAndTenantId(roleId, tenantId).map(RoleJpaEntity::getCode).orElse(null))
                .filter(code -> code != null)
                .toList();
        List<UUID> companyIds = companyMembershipRepository.findByUserIdAndTenantIdAndStatus(userId, tenantId, ACTIVE)
                .stream()
                .map(UserCompanyMembershipJpaEntity::getCompanyId)
                .toList();
        boolean tenantMembershipActive = tenantMembershipRepository
                .findByUserIdAndTenantId(userId, tenantId)
                .map(m -> ACTIVE.equals(m.getStatus()))
                .orElse(false);
        return UserDetailResponse.builder()
                .user(UserResponse.from(user))
                .roleCodes(roleCodes)
                .companyIds(companyIds)
                .branchIds(new ArrayList<>(tenantMembershipService.loadBranchScopes(userId, tenantId)))
                .departmentIds(new ArrayList<>(tenantMembershipService.loadDepartmentScopes(userId, tenantId)))
                .tenantMembershipActive(tenantMembershipActive)
                .build();
    }

    @Transactional
    public UserResponse create(UUID tenantId, CreateUserRequest request, UUID actorId) {
        if (userRepository.existsByTenantIdAndEmailIgnoreCase(tenantId, request.getEmail())) {
            throw new BusinessException("USER_EMAIL_EXISTS", "A user with this email already exists in the tenant");
        }
        UserJpaEntity user = new UserJpaEntity();
        user.setTenantId(tenantId);
        user.setEmail(request.getEmail().trim().toLowerCase());
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setStatus(ACTIVE);
        user = userRepository.save(user);

        tenantMembershipService.createTenantMembership(user.getId(), tenantId, false);
        if (request.getCompanyId() != null) {
            tenantMembershipService.createCompanyMembership(user.getId(), tenantId, request.getCompanyId(), true);
        }
        replaceRoles(tenantId, user.getId(), request.getRoleIds());
        tenantMembershipService.replaceBranchScopes(user.getId(), tenantId, request.getBranchIds());
        tenantMembershipService.replaceDepartmentScopes(user.getId(), tenantId, request.getDepartmentIds());

        auditHandler.record(tenantId, actorId, "USER_CREATED", user.getEmail(), null);
        return UserResponse.from(user);
    }

    @Transactional
    public UserResponse updateAccess(UUID tenantId, UUID userId, UpdateUserAccessRequest request, UUID actorId) {
        UserJpaEntity user = requireUser(tenantId, userId);
        replaceRoles(tenantId, userId, request.getRoleIds());
        if (request.getCompanyId() != null) {
            tenantMembershipService.createCompanyMembership(userId, tenantId, request.getCompanyId(), true);
        }
        tenantMembershipService.replaceBranchScopes(userId, tenantId, request.getBranchIds());
        tenantMembershipService.replaceDepartmentScopes(userId, tenantId, request.getDepartmentIds());
        auditHandler.record(tenantId, actorId, "USER_ACCESS_UPDATED", user.getEmail(), null);
        return UserResponse.from(user);
    }

    @Transactional
    public UserResponse deactivate(UUID tenantId, UUID userId, String reason, UUID actorId) {
        UserJpaEntity user = requireUser(tenantId, userId);
        user.setStatus(INACTIVE);
        user.setDeletedAt(Instant.now());
        userRepository.save(user);
        tenantMembershipRepository.findByUserIdAndTenantId(userId, tenantId).ifPresent(m -> {
            m.setStatus(INACTIVE);
            tenantMembershipRepository.save(m);
        });
        auditHandler.record(tenantId, actorId, "USER_DEACTIVATED", user.getEmail(), reason);
        return UserResponse.from(user);
    }

    private void replaceRoles(UUID tenantId, UUID userId, List<UUID> roleIds) {
        userRoleRepository.deleteByUserId(userId);
        if (roleIds == null) {
            return;
        }
        for (UUID roleId : roleIds) {
            RoleJpaEntity role = roleRepository.findByIdAndTenantId(roleId, tenantId)
                    .orElseThrow(() -> new ResourceNotFoundException("Role", roleId));
            UserRoleJpaEntity link = new UserRoleJpaEntity();
            link.setUserId(userId);
            link.setRoleId(role.getId());
            userRoleRepository.save(link);
        }
    }

    private UserJpaEntity requireUser(UUID tenantId, UUID userId) {
        return userRepository.findByIdAndTenantId(userId, tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));
    }
}
