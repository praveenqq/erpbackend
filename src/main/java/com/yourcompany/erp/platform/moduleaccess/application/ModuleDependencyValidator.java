package com.yourcompany.erp.platform.moduleaccess.application;

import com.yourcompany.erp.common.exception.BusinessException;
import com.yourcompany.erp.platform.moduleaccess.domain.ModuleCode;
import com.yourcompany.erp.platform.moduleaccess.domain.ModuleDefinition;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class ModuleDependencyValidator {

    private final TechnicalModuleRegistry technicalModuleRegistry;
    private final EntitlementService entitlementService;

    public void validateDependenciesMet(UUID tenantId, ModuleCode moduleCode) {
        ModuleDefinition definition = technicalModuleRegistry.find(moduleCode)
                .orElseThrow(() -> new BusinessException("MODULE_UNKNOWN", "Unknown module: " + moduleCode));

        for (ModuleCode dependency : definition.dependsOnModules()) {
            if (!entitlementService.isModuleEnabledFromStore(tenantId, dependency)) {
                throw new BusinessException("MODULE_DEPENDENCY_MISSING",
                        "Module %s requires %s to be enabled".formatted(moduleCode, dependency));
            }
        }
    }
}
