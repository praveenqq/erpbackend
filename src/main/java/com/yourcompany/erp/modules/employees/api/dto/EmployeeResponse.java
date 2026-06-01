package com.yourcompany.erp.modules.employees.api.dto;

import com.yourcompany.erp.modules.employees.domain.Employee;
import com.yourcompany.erp.modules.employees.domain.EmployeeStatus;
import lombok.Builder;
import lombok.Value;

import java.util.UUID;

@Value
@Builder
public class EmployeeResponse {

    UUID id;
    UUID tenantId;
    UUID companyId;
    String employeeCode;
    String fullName;
    String email;
    UUID departmentId;
    EmployeeStatus status;

    public static EmployeeResponse from(Employee employee) {
        return EmployeeResponse.builder()
                .id(employee.id())
                .tenantId(employee.tenantId())
                .companyId(employee.companyId())
                .employeeCode(employee.employeeCode())
                .fullName(employee.fullName())
                .email(employee.email())
                .departmentId(employee.departmentId())
                .status(employee.status())
                .build();
    }
}
