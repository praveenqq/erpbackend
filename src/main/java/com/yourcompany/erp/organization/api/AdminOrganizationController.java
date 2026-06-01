package com.yourcompany.erp.organization.api;

import com.yourcompany.erp.common.response.ApiResponse;
import com.yourcompany.erp.organization.api.dto.BranchResponse;
import com.yourcompany.erp.organization.api.dto.CompanyResponse;
import com.yourcompany.erp.organization.api.dto.CreateBranchRequest;
import com.yourcompany.erp.organization.api.dto.CreateDepartmentRequest;
import com.yourcompany.erp.organization.api.dto.DepartmentResponse;
import com.yourcompany.erp.organization.api.dto.UpdateCompanyRequest;
import com.yourcompany.erp.organization.application.OrganizationAdminService;
import com.yourcompany.erp.security.permission.PermissionCode;
import com.yourcompany.erp.tenancy.annotation.TenantRequired;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/v1/admin/organization")
@RequiredArgsConstructor
@TenantRequired
public class AdminOrganizationController {

    private final OrganizationAdminService organizationAdminService;

    @GetMapping("/company")
    @PreAuthorize("hasAnyAuthority('" + PermissionCode.TENANT_VIEW + "','" + PermissionCode.SUPER_ADMIN_ACCESS + "')")
    public ApiResponse<CompanyResponse> company() {
        return ApiResponse.ok(CompanyResponse.from(organizationAdminService.getCompany()));
    }

    @PatchMapping("/company")
    @PreAuthorize("hasAnyAuthority('" + PermissionCode.TENANT_UPDATE + "','" + PermissionCode.SUPER_ADMIN_ACCESS + "')")
    public ApiResponse<CompanyResponse> updateCompany(@Valid @RequestBody UpdateCompanyRequest request) {
        return ApiResponse.ok(
                CompanyResponse.from(organizationAdminService.updateCompany(request.getName())),
                "Company updated");
    }

    @GetMapping("/branches")
    @PreAuthorize("hasAnyAuthority('" + PermissionCode.TENANT_VIEW + "','" + PermissionCode.SUPER_ADMIN_ACCESS + "')")
    public ApiResponse<List<BranchResponse>> branches() {
        return ApiResponse.ok(organizationAdminService.listBranches().stream().map(BranchResponse::from).toList());
    }

    @PostMapping("/branches")
    @PreAuthorize("hasAnyAuthority('" + PermissionCode.TENANT_UPDATE + "','" + PermissionCode.SUPER_ADMIN_ACCESS + "')")
    public ApiResponse<BranchResponse> createBranch(@Valid @RequestBody CreateBranchRequest request) {
        return ApiResponse.ok(
                BranchResponse.from(organizationAdminService.createBranch(request.getCode(), request.getName())),
                "Branch created");
    }

    @GetMapping("/departments")
    @PreAuthorize("hasAnyAuthority('" + PermissionCode.TENANT_VIEW + "','" + PermissionCode.SUPER_ADMIN_ACCESS + "')")
    public ApiResponse<List<DepartmentResponse>> departments() {
        return ApiResponse.ok(
                organizationAdminService.listDepartments().stream().map(DepartmentResponse::from).toList());
    }

    @PostMapping("/departments")
    @PreAuthorize("hasAnyAuthority('" + PermissionCode.TENANT_UPDATE + "','" + PermissionCode.SUPER_ADMIN_ACCESS + "')")
    public ApiResponse<DepartmentResponse> createDepartment(@Valid @RequestBody CreateDepartmentRequest request) {
        return ApiResponse.ok(
                DepartmentResponse.from(organizationAdminService.createDepartment(request.getCode(), request.getName())),
                "Department created");
    }
}
