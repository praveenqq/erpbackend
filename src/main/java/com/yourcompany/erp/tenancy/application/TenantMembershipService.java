package com.yourcompany.erp.tenancy.application;

import com.yourcompany.erp.common.exception.BusinessException;
import com.yourcompany.erp.tenancy.infrastructure.persistence.UserBranchScopeJpaEntity;
import com.yourcompany.erp.tenancy.infrastructure.persistence.UserBranchScopeRepository;
import com.yourcompany.erp.tenancy.infrastructure.persistence.UserCompanyMembershipJpaEntity;
import com.yourcompany.erp.tenancy.infrastructure.persistence.UserCompanyMembershipRepository;
import com.yourcompany.erp.tenancy.infrastructure.persistence.UserDepartmentScopeJpaEntity;
import com.yourcompany.erp.tenancy.infrastructure.persistence.UserDepartmentScopeRepository;
import com.yourcompany.erp.tenancy.infrastructure.persistence.UserTenantMembershipJpaEntity;
import com.yourcompany.erp.tenancy.infrastructure.persistence.UserTenantMembershipRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TenantMembershipService {

    private static final String ACTIVE = "ACTIVE";

    private final UserTenantMembershipRepository tenantMembershipRepository;
    private final UserCompanyMembershipRepository companyMembershipRepository;
    private final UserBranchScopeRepository branchScopeRepository;
    private final UserDepartmentScopeRepository departmentScopeRepository;

    @Transactional(readOnly = true)
    public void assertMembership(UUID userId, UUID tenantId) {
        if (!tenantMembershipRepository.existsByUserIdAndTenantIdAndStatus(userId, tenantId, ACTIVE)) {
            throw new BusinessException("TENANT_MEMBERSHIP_DENIED",
                    "User is not a member of the requested tenant");
        }
    }

    @Transactional(readOnly = true)
    public Set<UUID> loadBranchScopes(UUID userId, UUID tenantId) {
        return branchScopeRepository.findByUserIdAndTenantId(userId, tenantId).stream()
                .map(UserBranchScopeJpaEntity::getBranchId)
                .collect(Collectors.toSet());
    }

    @Transactional(readOnly = true)
    public Set<UUID> loadDepartmentScopes(UUID userId, UUID tenantId) {
        return departmentScopeRepository.findByUserIdAndTenantId(userId, tenantId).stream()
                .map(UserDepartmentScopeJpaEntity::getDepartmentId)
                .collect(Collectors.toSet());
    }

    @Transactional
    public void createTenantMembership(UUID userId, UUID tenantId, boolean isDefault) {
        if (tenantMembershipRepository.findByUserIdAndTenantId(userId, tenantId).isPresent()) {
            return;
        }
        UserTenantMembershipJpaEntity m = new UserTenantMembershipJpaEntity();
        m.setUserId(userId);
        m.setTenantId(tenantId);
        m.setStatus(ACTIVE);
        m.setDefault(isDefault);
        m.setJoinedAt(Instant.now());
        tenantMembershipRepository.save(m);
    }

    @Transactional
    public void createCompanyMembership(UUID userId, UUID tenantId, UUID companyId, boolean isDefault) {
        if (companyMembershipRepository.findByUserIdAndTenantIdAndCompanyId(userId, tenantId, companyId).isPresent()) {
            return;
        }
        UserCompanyMembershipJpaEntity m = new UserCompanyMembershipJpaEntity();
        m.setUserId(userId);
        m.setTenantId(tenantId);
        m.setCompanyId(companyId);
        m.setStatus(ACTIVE);
        m.setDefault(isDefault);
        companyMembershipRepository.save(m);
    }

    @Transactional(readOnly = true)
    public List<UserTenantMembershipJpaEntity> listTenantsForUser(UUID userId) {
        return tenantMembershipRepository.findByUserIdAndStatus(userId, ACTIVE);
    }

    @Transactional
    public void replaceBranchScopes(UUID userId, UUID tenantId, List<UUID> branchIds) {
        branchScopeRepository.findByUserIdAndTenantId(userId, tenantId)
                .forEach(branchScopeRepository::delete);
        if (branchIds == null) {
            return;
        }
        for (UUID branchId : branchIds) {
            UserBranchScopeJpaEntity scope = new UserBranchScopeJpaEntity();
            scope.setUserId(userId);
            scope.setTenantId(tenantId);
            scope.setBranchId(branchId);
            branchScopeRepository.save(scope);
        }
    }

    @Transactional
    public void replaceDepartmentScopes(UUID userId, UUID tenantId, List<UUID> departmentIds) {
        departmentScopeRepository.findByUserIdAndTenantId(userId, tenantId)
                .forEach(departmentScopeRepository::delete);
        if (departmentIds == null) {
            return;
        }
        for (UUID departmentId : departmentIds) {
            UserDepartmentScopeJpaEntity scope = new UserDepartmentScopeJpaEntity();
            scope.setUserId(userId);
            scope.setTenantId(tenantId);
            scope.setDepartmentId(departmentId);
            departmentScopeRepository.save(scope);
        }
    }
}
