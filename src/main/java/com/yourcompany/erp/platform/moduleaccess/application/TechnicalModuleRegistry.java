package com.yourcompany.erp.platform.moduleaccess.application;

import com.yourcompany.erp.platform.moduleaccess.domain.ModuleCode;
import com.yourcompany.erp.platform.moduleaccess.domain.ModuleDefinition;
import com.yourcompany.erp.platform.moduleaccess.domain.ModuleType;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * Technical module registry: commercial entitlement + technical dependency metadata.
 */
@Component
public class TechnicalModuleRegistry {

    private final Map<ModuleCode, ModuleDefinition> definitions = new EnumMap<>(ModuleCode.class);

    public TechnicalModuleRegistry() {
        register(ModuleCode.HCM, "Human Capital Management", ModuleType.HCM, Set.of(), Set.of(), true, false, false);
        register(ModuleCode.EMPLOYEES, "Employees", ModuleType.HCM, Set.of(ModuleCode.HCM), Set.of(), false, false, true);
        register(ModuleCode.LEAVE, "Leave", ModuleType.HCM, Set.of(ModuleCode.EMPLOYEES), Set.of("WORKFLOW"), false, true, false);
        register(ModuleCode.ATTENDANCE, "Attendance", ModuleType.HCM, Set.of(ModuleCode.EMPLOYEES), Set.of(), false, true, false);
        register(ModuleCode.PAYROLL, "Payroll", ModuleType.HCM,
                Set.of(ModuleCode.EMPLOYEES, ModuleCode.LEAVE, ModuleCode.ATTENDANCE), Set.of("WORKFLOW"), false, true, false);
        register(ModuleCode.EXPENSES, "Expenses", ModuleType.OPERATIONS,
                Set.of(ModuleCode.EMPLOYEES), Set.of("WORKFLOW", "FINANCE"), false, true, false);
        register(ModuleCode.REQUISITIONS, "Requisitions", ModuleType.OPERATIONS,
                Set.of(ModuleCode.EMPLOYEES), Set.of("WORKFLOW"), false, true, false);
        register(ModuleCode.PROCUREMENT, "Procurement", ModuleType.OPERATIONS,
                Set.of(ModuleCode.REQUISITIONS), Set.of("WORKFLOW", "FINANCE"), false, true, false);
        register(ModuleCode.FINANCE, "Finance", ModuleType.FINANCE, Set.of(), Set.of(), false, true, false);
        register(ModuleCode.INVOICES, "Invoices", ModuleType.FINANCE,
                Set.of(ModuleCode.FINANCE), Set.of("WORKFLOW"), false, true, false);
        register(ModuleCode.REPORTS, "Reports", ModuleType.ANALYTICS, Set.of(), Set.of(), false, false, true);
    }

    public Optional<ModuleDefinition> find(ModuleCode code) {
        return Optional.ofNullable(definitions.get(code));
    }

    public Set<ModuleCode> allCodes() {
        return definitions.keySet();
    }

    private void register(ModuleCode code, String name, ModuleType type, Set<ModuleCode> dependsOnModules,
                          Set<String> platformCapabilities, boolean core, boolean paid, boolean enabledByDefault) {
        definitions.put(code, new ModuleDefinition(
                code, name, type, Set.copyOf(dependsOnModules), Set.copyOf(platformCapabilities),
                core, paid, enabledByDefault));
    }
}
