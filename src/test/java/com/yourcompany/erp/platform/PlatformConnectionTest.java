package com.yourcompany.erp.platform;

import com.yourcompany.erp.platform.moduleaccess.application.ModulePermissionMapper;
import com.yourcompany.erp.platform.moduleaccess.domain.ModuleCode;
import com.yourcompany.erp.platform.provisioning.application.dto.TenantSetupProgressView;
import com.yourcompany.erp.platform.provisioning.domain.TenantSetupStep;
import com.yourcompany.erp.security.permission.PermissionCode;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class PlatformConnectionTest {

    @Test
    void modulePermissionMapper_requiresExpensePermissionForExpensesModule() {
        assertFalse(ModulePermissionMapper.hasViewPermission(ModuleCode.EXPENSES, Set.of()));
        assertTrue(ModulePermissionMapper.hasViewPermission(
                ModuleCode.EXPENSES, Set.of(PermissionCode.EXPENSE_APPROVE)));
    }

    @Test
    void setupProgress_minimumCompleteRequiresProfileAndDepartments() {
        var incomplete = TenantSetupProgressView.of(40,
                java.util.List.of(TenantSetupStep.COMPANY_PROFILE.name()),
                java.util.List.of(TenantSetupStep.DEPARTMENTS.name()),
                java.util.List.of(TenantSetupStep.DEPARTMENTS.name()));
        assertFalse(incomplete.minimumSetupComplete());

        var complete = TenantSetupProgressView.of(60,
                java.util.List.of(
                        TenantSetupStep.COMPANY_PROFILE.name(),
                        TenantSetupStep.DEPARTMENTS.name()),
                java.util.List.of(),
                java.util.List.of());
        assertTrue(complete.minimumSetupComplete());
    }
}
