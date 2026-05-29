package com.yourcompany.erp.platform.moduleaccess;

import com.yourcompany.erp.platform.moduleaccess.application.EntitlementDecisionService;
import com.yourcompany.erp.platform.moduleaccess.application.EntitlementService;
import com.yourcompany.erp.platform.moduleaccess.application.ModuleDependencyValidator;
import com.yourcompany.erp.platform.moduleaccess.application.TechnicalModuleRegistry;
import com.yourcompany.erp.platform.moduleaccess.domain.ModuleCode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ModuleDependencyValidatorTest {

    @Mock
    private EntitlementService entitlementService;
    @InjectMocks
    private ModuleDependencyValidator validator;

    private final TechnicalModuleRegistry registry = new TechnicalModuleRegistry();

    @Test
    void rejectsPayrollWithoutDependencies() {
        ModuleDependencyValidator v = new ModuleDependencyValidator(registry, entitlementService);
        UUID tenantId = UUID.randomUUID();
        assertThrows(Exception.class, () -> v.validateDependenciesMet(tenantId, ModuleCode.PAYROLL));
    }

    @Test
    void allowsExpensesWhenEmployeesEnabled() {
        ModuleDependencyValidator v = new ModuleDependencyValidator(registry, entitlementService);
        UUID tenantId = UUID.randomUUID();
        when(entitlementService.isModuleEnabledFromStore(tenantId, ModuleCode.EMPLOYEES)).thenReturn(true);
        assertDoesNotThrow(() -> v.validateDependenciesMet(tenantId, ModuleCode.EXPENSES));
    }
}
