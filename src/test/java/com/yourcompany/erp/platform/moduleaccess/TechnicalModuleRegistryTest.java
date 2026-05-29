package com.yourcompany.erp.platform.moduleaccess;

import com.yourcompany.erp.platform.moduleaccess.application.TechnicalModuleRegistry;
import com.yourcompany.erp.platform.moduleaccess.domain.ModuleCode;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class TechnicalModuleRegistryTest {

    private final TechnicalModuleRegistry registry = new TechnicalModuleRegistry();

    @Test
    void payroll_declaresEmployeeDependencies() {
        var payroll = registry.find(ModuleCode.PAYROLL).orElseThrow();
        assertTrue(payroll.dependsOnModules().contains(ModuleCode.EMPLOYEES));
        assertTrue(payroll.dependsOnModules().contains(ModuleCode.LEAVE));
        assertTrue(payroll.dependsOnModules().contains(ModuleCode.ATTENDANCE));
    }

    @Test
    void expenses_declaresWorkflowDependency() {
        var expenses = registry.find(ModuleCode.EXPENSES).orElseThrow();
        assertTrue(expenses.dependsOnPlatformCapabilities().contains("WORKFLOW"));
    }
}
