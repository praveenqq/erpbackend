package com.yourcompany.erp.organization.application;

import com.yourcompany.erp.common.exception.BusinessException;
import com.yourcompany.erp.common.exception.ResourceNotFoundException;
import com.yourcompany.erp.organization.infrastructure.persistence.BranchJpaEntity;
import com.yourcompany.erp.organization.infrastructure.persistence.BranchRepository;
import com.yourcompany.erp.organization.infrastructure.persistence.CompanyJpaEntity;
import com.yourcompany.erp.organization.infrastructure.persistence.CompanyRepository;
import com.yourcompany.erp.organization.infrastructure.persistence.DepartmentJpaEntity;
import com.yourcompany.erp.organization.infrastructure.persistence.DepartmentRepository;
import com.yourcompany.erp.tenancy.guard.TenantAccessGuard;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrganizationAdminService {

    private final CompanyRepository companyRepository;
    private final BranchRepository branchRepository;
    private final DepartmentRepository departmentRepository;
    private final TenantAccessGuard tenantAccessGuard;

    @Transactional(readOnly = true)
    public CompanyJpaEntity getCompany() {
        UUID tenantId = tenantAccessGuard.requireTenantId();
        return companyRepository.findByTenantId(tenantId).stream()
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Company", tenantId));
    }

    @Transactional
    public CompanyJpaEntity updateCompany(String name) {
        CompanyJpaEntity company = getCompany();
        company.setName(name);
        return companyRepository.save(company);
    }

    @Transactional(readOnly = true)
    public List<BranchJpaEntity> listBranches() {
        CompanyJpaEntity company = getCompany();
        return branchRepository.findByTenantIdAndCompanyId(company.getTenantId(), company.getId());
    }

    @Transactional
    public BranchJpaEntity createBranch(String code, String name) {
        CompanyJpaEntity company = getCompany();
        if (branchRepository.findByTenantIdAndCompanyIdAndCode(company.getTenantId(), company.getId(), code).isPresent()) {
            throw new BusinessException("BRANCH_CODE_EXISTS", "Branch code already exists");
        }
        BranchJpaEntity branch = new BranchJpaEntity();
        branch.setTenantId(company.getTenantId());
        branch.setCompanyId(company.getId());
        branch.setCode(code);
        branch.setName(name);
        return branchRepository.save(branch);
    }

    @Transactional(readOnly = true)
    public List<DepartmentJpaEntity> listDepartments() {
        CompanyJpaEntity company = getCompany();
        return departmentRepository.findByTenantIdAndCompanyId(company.getTenantId(), company.getId());
    }

    @Transactional
    public DepartmentJpaEntity createDepartment(String code, String name) {
        CompanyJpaEntity company = getCompany();
        if (departmentRepository.findByTenantIdAndCompanyIdAndCode(company.getTenantId(), company.getId(), code).isPresent()) {
            throw new BusinessException("DEPARTMENT_CODE_EXISTS", "Department code already exists");
        }
        DepartmentJpaEntity department = new DepartmentJpaEntity();
        department.setTenantId(company.getTenantId());
        department.setCompanyId(company.getId());
        department.setCode(code);
        department.setName(name);
        return departmentRepository.save(department);
    }
}
