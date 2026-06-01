package com.yourcompany.erp.modules.employees.infrastructure.persistence;

import com.yourcompany.erp.modules.employees.domain.Employee;
import org.springframework.stereotype.Component;

@Component
public class EmployeeMapper {

    public Employee toDomain(EmployeeJpaEntity entity) {
        return new Employee(
                entity.getId(),
                entity.getTenantId(),
                entity.getCompanyId(),
                entity.getEmployeeCode(),
                entity.getFullName(),
                entity.getEmail(),
                entity.getDepartmentId(),
                entity.getStatus());
    }

    public EmployeeJpaEntity toEntity(Employee employee) {
        EmployeeJpaEntity entity = new EmployeeJpaEntity();
        entity.setId(employee.id());
        entity.setTenantId(employee.tenantId());
        entity.setCompanyId(employee.companyId());
        entity.setEmployeeCode(employee.employeeCode());
        entity.setFullName(employee.fullName());
        entity.setEmail(employee.email());
        entity.setDepartmentId(employee.departmentId());
        entity.setStatus(employee.status());
        return entity;
    }
}
