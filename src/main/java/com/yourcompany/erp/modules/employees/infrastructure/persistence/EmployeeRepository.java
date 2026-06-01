package com.yourcompany.erp.modules.employees.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EmployeeRepository extends JpaRepository<EmployeeJpaEntity, UUID> {

    List<EmployeeJpaEntity> findByTenantIdOrderByFullNameAsc(UUID tenantId);

    Optional<EmployeeJpaEntity> findByTenantIdAndId(UUID tenantId, UUID id);

    boolean existsByTenantIdAndEmployeeCode(UUID tenantId, String employeeCode);
}
