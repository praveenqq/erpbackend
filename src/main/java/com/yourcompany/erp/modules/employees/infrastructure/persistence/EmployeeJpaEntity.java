package com.yourcompany.erp.modules.employees.infrastructure.persistence;

import com.yourcompany.erp.modules.employees.domain.EmployeeStatus;
import com.yourcompany.erp.sharedkernel.entity.TenantScopedEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.SQLRestriction;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "employees")
@Getter
@Setter
@SQLRestriction("deleted_at IS NULL")
public class EmployeeJpaEntity extends TenantScopedEntity {

    @Column(name = "employee_code", nullable = false, length = 100)
    private String employeeCode;

    @Column(name = "full_name", nullable = false)
    private String fullName;

    @Column
    private String email;

    @Column(name = "department_id")
    private UUID departmentId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private EmployeeStatus status = EmployeeStatus.ACTIVE;

    @Column(name = "deleted_at")
    private Instant deletedAt;
}
