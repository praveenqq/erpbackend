package com.yourcompany.erp.modules.employees.application;

import com.yourcompany.erp.common.exception.BusinessException;
import com.yourcompany.erp.common.exception.ResourceNotFoundException;
import com.yourcompany.erp.modules.employees.domain.Employee;
import com.yourcompany.erp.modules.employees.domain.EmployeeStatus;
import com.yourcompany.erp.modules.employees.infrastructure.persistence.EmployeeJpaEntity;
import com.yourcompany.erp.modules.employees.infrastructure.persistence.EmployeeMapper;
import com.yourcompany.erp.modules.employees.infrastructure.persistence.EmployeeRepository;
import com.yourcompany.erp.platform.moduleaccess.annotation.RequiresModule;
import com.yourcompany.erp.platform.moduleaccess.domain.ModuleCode;
import com.yourcompany.erp.platform.subscriptions.internal.SubscriptionInternalApi;
import com.yourcompany.erp.tenancy.guard.TenantAccessGuard;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@RequiresModule(ModuleCode.EMPLOYEES)
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final EmployeeMapper employeeMapper;
    private final TenantAccessGuard tenantAccessGuard;
    private final SubscriptionInternalApi subscriptionInternalApi;

    @Transactional(readOnly = true)
    public List<Employee> listForTenant() {
        UUID tenantId = tenantAccessGuard.requireTenantId();
        return employeeRepository.findByTenantIdOrderByFullNameAsc(tenantId).stream()
                .map(employeeMapper::toDomain)
                .toList();
    }

    @Transactional(readOnly = true)
    public Employee getById(UUID id) {
        UUID tenantId = tenantAccessGuard.requireTenantId();
        return employeeRepository.findByTenantIdAndId(tenantId, id)
                .map(employeeMapper::toDomain)
                .orElseThrow(() -> new ResourceNotFoundException("Employee", id));
    }

    @Transactional
    public Employee create(UUID companyId, String employeeCode, String fullName, String email,
                           UUID departmentId) {
        UUID tenantId = tenantAccessGuard.requireTenantId();
        subscriptionInternalApi.beforeEmployeeCreated(tenantId);
        if (employeeRepository.existsByTenantIdAndEmployeeCode(tenantId, employeeCode)) {
            throw new BusinessException("EMPLOYEE_CODE_EXISTS", "Employee code already exists");
        }
        Employee employee = new Employee(
                UUID.randomUUID(), tenantId, companyId, employeeCode, fullName, email, departmentId,
                EmployeeStatus.ACTIVE);
        Employee saved = employeeMapper.toDomain(employeeRepository.save(employeeMapper.toEntity(employee)));
        subscriptionInternalApi.afterEmployeeCreated(tenantId);
        return saved;
    }

    @Transactional
    public Employee update(UUID id, String fullName, String email, UUID departmentId, EmployeeStatus status) {
        UUID tenantId = tenantAccessGuard.requireTenantId();
        EmployeeJpaEntity entity = employeeRepository.findByTenantIdAndId(tenantId, id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee", id));
        entity.setFullName(fullName);
        entity.setEmail(email);
        entity.setDepartmentId(departmentId);
        if (status != null) {
            entity.setStatus(status);
        }
        return employeeMapper.toDomain(employeeRepository.save(entity));
    }
}
