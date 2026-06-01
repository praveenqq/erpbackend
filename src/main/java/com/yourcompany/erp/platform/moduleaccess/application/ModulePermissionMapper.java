package com.yourcompany.erp.platform.moduleaccess.application;

import com.yourcompany.erp.platform.moduleaccess.domain.ModuleCode;
import com.yourcompany.erp.security.permission.PermissionCode;

import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * Maps modules to minimum permission required for navigation visibility.
 * Backend enforcement still uses {@code @RequiresModule} and permission checks on actions.
 */
public final class ModulePermissionMapper {

    private static final Map<ModuleCode, Set<String>> VIEW_PERMISSIONS = new EnumMap<>(ModuleCode.class);

    static {
        VIEW_PERMISSIONS.put(ModuleCode.EMPLOYEES, Set.of(PermissionCode.EMPLOYEE_VIEW, PermissionCode.EMPLOYEE_MANAGE));
        VIEW_PERMISSIONS.put(ModuleCode.EXPENSES, Set.of(PermissionCode.EXPENSE_APPROVE));
        VIEW_PERMISSIONS.put(ModuleCode.LEAVE, Set.of(PermissionCode.LEAVE_APPROVE));
        VIEW_PERMISSIONS.put(ModuleCode.REQUISITIONS, Set.of(PermissionCode.REQUISITION_APPROVE));
        VIEW_PERMISSIONS.put(ModuleCode.PAYROLL, Set.of(PermissionCode.PAYROLL_RUN));
    }

    private ModulePermissionMapper() {
    }

    public static Optional<Set<String>> viewPermissions(ModuleCode moduleCode) {
        return Optional.ofNullable(VIEW_PERMISSIONS.get(moduleCode));
    }

    public static boolean hasViewPermission(ModuleCode moduleCode, Set<String> userPermissions) {
        Set<String> required = VIEW_PERMISSIONS.get(moduleCode);
        if (required == null || required.isEmpty()) {
            return true;
        }
        return required.stream().anyMatch(userPermissions::contains);
    }
}
