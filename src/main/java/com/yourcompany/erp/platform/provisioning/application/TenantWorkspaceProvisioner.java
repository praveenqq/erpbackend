package com.yourcompany.erp.platform.provisioning.application;

import com.yourcompany.erp.identity.infrastructure.persistence.*;
import com.yourcompany.erp.organization.infrastructure.persistence.CompanyJpaEntity;
import com.yourcompany.erp.organization.infrastructure.persistence.CompanyRepository;
import com.yourcompany.erp.platform.moduleaccess.domain.ModuleCode;
import com.yourcompany.erp.organization.infrastructure.persistence.BranchJpaEntity;
import com.yourcompany.erp.organization.infrastructure.persistence.BranchRepository;
import com.yourcompany.erp.organization.infrastructure.persistence.DepartmentJpaEntity;
import com.yourcompany.erp.organization.infrastructure.persistence.DepartmentRepository;
import com.yourcompany.erp.tenancy.application.TenantMembershipService;
import com.yourcompany.erp.platform.provisioning.infrastructure.persistence.DocumentNumberingSeriesJpaEntity;
import com.yourcompany.erp.platform.provisioning.infrastructure.persistence.DocumentNumberingSeriesRepository;
import com.yourcompany.erp.platform.tenants.domain.Tenant;
import com.yourcompany.erp.platform.subscriptions.internal.SubscriptionInternalApi;
import com.yourcompany.erp.platform.tenants.internal.TenantInternalApi;
import com.yourcompany.erp.platform.workflow.internal.WorkflowInternalApi;
import com.yourcompany.erp.security.permission.PermissionCode;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class TenantWorkspaceProvisioner {

    private static final String DEFAULT_COMPANY_CODE = "MAIN";
    private static final String ROLE_TENANT_ADMIN = "TENANT_ADMIN";
    private static final String ROLE_TENANT_OWNER = "TENANT_OWNER";
    private static final String ROLE_HR_ADMIN = "HR_ADMIN";
    private static final String ROLE_FINANCE_ADMIN = "FINANCE_ADMIN";
    private static final String ROLE_MANAGER = "MANAGER";
    private static final String ROLE_EMPLOYEE = "EMPLOYEE";
    private static final List<String> DEFAULT_PERMISSIONS = List.of(
            PermissionCode.EMPLOYEE_CREATE,
            PermissionCode.EXPENSE_APPROVE,
            PermissionCode.LEAVE_APPROVE,
            PermissionCode.REQUISITION_APPROVE);

    private final CompanyRepository companyRepository;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;
    private final RolePermissionRepository rolePermissionRepository;
    private final UserRoleRepository userRoleRepository;
    private final WorkflowInternalApi workflowInternalApi;
    private final DocumentNumberingSeriesRepository numberingSeriesRepository;
    private final TenantInternalApi tenantInternalApi;
    private final BranchRepository branchRepository;
    private final DepartmentRepository departmentRepository;
    private final TenantMembershipService tenantMembershipService;
    private final PasswordEncoder passwordEncoder;
    private final SubscriptionInternalApi subscriptionInternalApi;

    public UUID createDefaultCompany(Tenant tenant) {
        return companyRepository.findByTenantIdAndCode(tenant.getId(), DEFAULT_COMPANY_CODE)
                .map(CompanyJpaEntity::getId)
                .orElseGet(() -> {
                    subscriptionInternalApi.beforeCompanyCreated(tenant.getId());
                    CompanyJpaEntity company = new CompanyJpaEntity();
                    company.setTenantId(tenant.getId());
                    company.setCode(DEFAULT_COMPANY_CODE);
                    company.setName(tenant.getLegalName());
                    UUID companyId = companyRepository.save(company).getId();
                    subscriptionInternalApi.afterCompanyCreated(tenant.getId());
                    return companyId;
                });
    }

    public void seedDefaultRoles(Tenant tenant) {
        ensureRole(tenant.getId(), ROLE_TENANT_OWNER, "Tenant Owner");
        ensureRole(tenant.getId(), ROLE_TENANT_ADMIN, "Tenant Administrator");
        ensureRole(tenant.getId(), ROLE_HR_ADMIN, "HR Administrator");
        ensureRole(tenant.getId(), ROLE_FINANCE_ADMIN, "Finance Administrator");
        ensureRole(tenant.getId(), ROLE_MANAGER, "Manager");
        ensureRole(tenant.getId(), ROLE_EMPLOYEE, "Employee");
    }

    public void seedPermissionsAndBindings(Tenant tenant) {
        RoleJpaEntity adminRole = roleRepository.findByTenantIdAndCode(tenant.getId(), ROLE_TENANT_ADMIN)
                .orElseThrow();
        for (String permCode : DEFAULT_PERMISSIONS) {
            PermissionJpaEntity permission = ensurePermission(permCode);
            if (!rolePermissionRepository.existsByRoleIdAndPermissionId(adminRole.getId(), permission.getId())) {
                RolePermissionJpaEntity rp = new RolePermissionJpaEntity();
                rp.setRoleId(adminRole.getId());
                rp.setPermissionId(permission.getId());
                rolePermissionRepository.save(rp);
            }
        }
    }

    public UUID createAdminUser(Tenant tenant) {
        String email = resolveAdminEmail(tenant);
        return userRepository.findByTenantIdAndEmailIgnoreCase(tenant.getId(), email)
                .map(UserJpaEntity::getId)
                .orElseGet(() -> {
                    subscriptionInternalApi.beforeUserCreated(tenant.getId());
                    UserJpaEntity u = new UserJpaEntity();
                    u.setTenantId(tenant.getId());
                    u.setEmail(email);
                    u.setFirstName("Admin");
                    u.setLastName(tenant.getDisplayName());
                    u.setPasswordHash(passwordEncoder.encode(UUID.randomUUID().toString()));
                    u.setStatus("ACTIVE");
                    UserJpaEntity user = userRepository.save(u);
                    subscriptionInternalApi.afterUserCreated(tenant.getId());
                    bindAdminRole(tenant, user);
                    return user.getId();
                });
    }

    private void bindAdminRole(Tenant tenant, UserJpaEntity user) {
        RoleJpaEntity adminRole = roleRepository.findByTenantIdAndCode(tenant.getId(), ROLE_TENANT_ADMIN)
                .orElseThrow();
        if (!userRoleRepository.existsByUserIdAndRoleId(user.getId(), adminRole.getId())) {
            UserRoleJpaEntity ur = new UserRoleJpaEntity();
            ur.setUserId(user.getId());
            ur.setRoleId(adminRole.getId());
            userRoleRepository.save(ur);
        }
        tenantInternalApi.updateOwnerUserIdIfAbsent(tenant.getId(), user.getId());
    }

    public void seedWorkflowTemplates(Tenant tenant) {
        seedWorkflow(tenant.getId(), ModuleCode.EXPENSES.name());
    }

    public void seedNumberingSeries(Tenant tenant) {
        seedSeries(tenant.getId(), "EXPENSE", "EXP-");
        seedSeries(tenant.getId(), "REQUISITION", "REQ-");
        seedSeries(tenant.getId(), "INVOICE", "INV-");
        seedSeries(tenant.getId(), "EMPLOYEE", "EMP-");
        seedSeries(tenant.getId(), "PO", "PO-");
    }

    public void seedOrgDefaults(Tenant tenant) {
        UUID companyId = createDefaultCompany(tenant);
        branchRepository.findByTenantIdAndCompanyIdAndCode(tenant.getId(), companyId, "HQ")
                .orElseGet(() -> {
                    BranchJpaEntity branch = new BranchJpaEntity();
                    branch.setTenantId(tenant.getId());
                    branch.setCompanyId(companyId);
                    branch.setCode("HQ");
                    branch.setName("Head Office");
                    return branchRepository.save(branch);
                });
        departmentRepository.findByTenantIdAndCompanyIdAndCode(tenant.getId(), companyId, "ADMIN")
                .orElseGet(() -> {
                    DepartmentJpaEntity dept = new DepartmentJpaEntity();
                    dept.setTenantId(tenant.getId());
                    dept.setCompanyId(companyId);
                    dept.setCode("ADMIN");
                    dept.setName("Administration");
                    return departmentRepository.save(dept);
                });
    }

    public void createAdminMemberships(Tenant tenant) {
        UUID companyId = createDefaultCompany(tenant);
        UUID adminUserId = createAdminUser(tenant);
        tenantMembershipService.createTenantMembership(adminUserId, tenant.getId(), true);
        tenantMembershipService.createCompanyMembership(adminUserId, tenant.getId(), companyId, true);
    }

    private void seedWorkflow(UUID tenantId, String moduleCode) {
        workflowInternalApi.seedApprovalWorkflow(tenantId, moduleCode);
    }

    private void seedSeries(UUID tenantId, String documentType, String prefix) {
        if (numberingSeriesRepository.findByTenantIdAndDocumentType(tenantId, documentType).isPresent()) {
            return;
        }
        DocumentNumberingSeriesJpaEntity series = new DocumentNumberingSeriesJpaEntity();
        series.setTenantId(tenantId);
        series.setDocumentType(documentType);
        series.setPrefix(prefix);
        numberingSeriesRepository.save(series);
    }

    private RoleJpaEntity ensureRole(UUID tenantId, String code, String name) {
        return roleRepository.findByTenantIdAndCode(tenantId, code).orElseGet(() -> {
            RoleJpaEntity role = new RoleJpaEntity();
            role.setTenantId(tenantId);
            role.setCode(code);
            role.setName(name);
            return roleRepository.save(role);
        });
    }

    private PermissionJpaEntity ensurePermission(String code) {
        return permissionRepository.findByCode(code).orElseGet(() -> {
            PermissionJpaEntity p = new PermissionJpaEntity();
            p.setCode(code);
            p.setDescription(code);
            return permissionRepository.save(p);
        });
    }

    private String resolveAdminEmail(Tenant tenant) {
        if (tenant.getPrimaryContactEmail() != null && !tenant.getPrimaryContactEmail().isBlank()) {
            return tenant.getPrimaryContactEmail().trim().toLowerCase();
        }
        return "admin@" + tenant.getSlug() + ".local";
    }
}
