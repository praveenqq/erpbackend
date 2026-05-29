package com.yourcompany.erp.platform.moduleaccess;

import com.yourcompany.erp.platform.moduleaccess.application.EntitlementService;
import com.yourcompany.erp.platform.moduleaccess.application.ModuleDependencyGraphService;
import com.yourcompany.erp.platform.moduleaccess.application.TechnicalModuleRegistry;
import com.yourcompany.erp.platform.moduleaccess.domain.ModuleCode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ModuleDependencyGraphServiceTest {

    @Mock
    private EntitlementService entitlementService;

    @Test
    void detectsPayrollDependents() {
        ModuleDependencyGraphService graph = new ModuleDependencyGraphService(new TechnicalModuleRegistry());
        assertFalse(graph.getDirectDependents(ModuleCode.EMPLOYEES).isEmpty());
        assertTrue(graph.getDirectDependents(ModuleCode.EMPLOYEES).contains(ModuleCode.PAYROLL));
    }

    @Test
    void assertNoCircularDependencies() {
        ModuleDependencyGraphService graph = new ModuleDependencyGraphService(new TechnicalModuleRegistry());
        graph.assertNoCircularDependencies();
    }

    @Test
    void blocksDeactivationWhenDependentActive() {
        ModuleDependencyGraphService graph = new ModuleDependencyGraphService(new TechnicalModuleRegistry());
        UUID tenantId = UUID.randomUUID();
        when(entitlementService.isModuleEnabledFromStore(tenantId, ModuleCode.PAYROLL)).thenReturn(true);
        org.junit.jupiter.api.Assertions.assertThrows(Exception.class,
                () -> graph.assertCanDeactivate(ModuleCode.EMPLOYEES, entitlementService, tenantId));
    }
}
