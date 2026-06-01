package com.yourcompany.erp.modules.employees.api;

import com.yourcompany.erp.common.response.ApiResponse;
import com.yourcompany.erp.modules.employees.api.dto.CreateEmployeeRequest;
import com.yourcompany.erp.modules.employees.api.dto.EmployeeResponse;
import com.yourcompany.erp.modules.employees.api.dto.UpdateEmployeeRequest;
import com.yourcompany.erp.modules.employees.application.EmployeeService;
import com.yourcompany.erp.platform.moduleaccess.annotation.RequiresModule;
import com.yourcompany.erp.platform.moduleaccess.domain.ModuleCode;
import com.yourcompany.erp.security.permission.PermissionCode;
import com.yourcompany.erp.tenancy.annotation.TenantRequired;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/v1/employees")
@RequiredArgsConstructor
@TenantRequired
@RequiresModule(ModuleCode.EMPLOYEES)
public class EmployeeController {

    private final EmployeeService employeeService;

    @GetMapping
    @PreAuthorize("hasAnyAuthority('" + PermissionCode.EMPLOYEE_VIEW + "','"
            + PermissionCode.EMPLOYEE_MANAGE + "','" + PermissionCode.SUPER_ADMIN_ACCESS + "')")
    public ApiResponse<List<EmployeeResponse>> list() {
        return ApiResponse.ok(employeeService.listForTenant().stream().map(EmployeeResponse::from).toList());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('" + PermissionCode.EMPLOYEE_VIEW + "','"
            + PermissionCode.EMPLOYEE_MANAGE + "','" + PermissionCode.SUPER_ADMIN_ACCESS + "')")
    public ApiResponse<EmployeeResponse> get(@PathVariable UUID id) {
        return ApiResponse.ok(EmployeeResponse.from(employeeService.getById(id)));
    }

    @PostMapping
    @PreAuthorize("hasAnyAuthority('" + PermissionCode.EMPLOYEE_MANAGE + "','"
            + PermissionCode.SUPER_ADMIN_ACCESS + "')")
    public ApiResponse<EmployeeResponse> create(@Valid @RequestBody CreateEmployeeRequest request) {
        return ApiResponse.ok(EmployeeResponse.from(employeeService.create(
                request.getCompanyId(),
                request.getEmployeeCode(),
                request.getFullName(),
                request.getEmail(),
                request.getDepartmentId())), "Employee created");
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('" + PermissionCode.EMPLOYEE_MANAGE + "','"
            + PermissionCode.SUPER_ADMIN_ACCESS + "')")
    public ApiResponse<EmployeeResponse> update(@PathVariable UUID id,
                                                @Valid @RequestBody UpdateEmployeeRequest request) {
        return ApiResponse.ok(EmployeeResponse.from(employeeService.update(
                id, request.getFullName(), request.getEmail(), request.getDepartmentId(), request.getStatus())),
                "Employee updated");
    }
}
