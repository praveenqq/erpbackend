package com.yourcompany.erp.modules.employees.domain;

import java.util.UUID;

public record Employee(
        UUID id,
        UUID tenantId,
        UUID companyId,
        String employeeCode,
        String fullName,
        String email,
        UUID departmentId,
        EmployeeStatus status) {
}
