package com.yourcompany.erp.platform.moduleaccess.application;

import com.yourcompany.erp.common.exception.BusinessException;
import com.yourcompany.erp.platform.moduleaccess.domain.ModuleCode;
import com.yourcompany.erp.platform.moduleaccess.domain.ModuleDefinition;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class ModuleDependencyGraphService {

    private final TechnicalModuleRegistry technicalModuleRegistry;

    public Set<ModuleCode> getTransitiveDependencies(ModuleCode moduleCode) {
        Set<ModuleCode> result = new LinkedHashSet<>();
        collectDependencies(moduleCode, result, new HashSet<>());
        return result;
    }

    public List<ModuleCode> getDirectDependents(ModuleCode moduleCode) {
        List<ModuleCode> dependents = new ArrayList<>();
        for (ModuleCode code : technicalModuleRegistry.allCodes()) {
            technicalModuleRegistry.find(code).ifPresent(def -> {
                if (def.dependsOnModules().contains(moduleCode)) {
                    dependents.add(code);
                }
            });
        }
        return dependents;
    }

    public void assertCanDeactivate(ModuleCode moduleCode, EntitlementService entitlementService,
                                    java.util.UUID tenantId) {
        for (ModuleCode dependent : getDirectDependents(moduleCode)) {
            if (entitlementService.isModuleEnabledFromStore(tenantId, dependent)) {
                throw new BusinessException("MODULE_DEPENDENCY_CONFLICT",
                        "Cannot disable %s because %s depends on it".formatted(moduleCode, dependent));
            }
        }
    }

    public Map<ModuleCode, Set<ModuleCode>> buildGraph() {
        Map<ModuleCode, Set<ModuleCode>> graph = new EnumMap<>(ModuleCode.class);
        for (ModuleCode code : technicalModuleRegistry.allCodes()) {
            graph.put(code, technicalModuleRegistry.find(code)
                    .map(ModuleDefinition::dependsOnModules)
                    .orElse(Set.of()));
        }
        return graph;
    }

    public void assertNoCircularDependencies() {
        for (ModuleCode code : technicalModuleRegistry.allCodes()) {
            if (hasCycle(code, new HashSet<>(), new HashSet<>())) {
                throw new IllegalStateException("Circular module dependency detected involving " + code);
            }
        }
    }

    private boolean hasCycle(ModuleCode current, Set<ModuleCode> visiting, Set<ModuleCode> visited) {
        if (!visiting.add(current)) {
            return true;
        }
        if (!visited.add(current)) {
            visiting.remove(current);
            return false;
        }
        for (ModuleCode dep : getDirectDependencies(current)) {
            if (hasCycle(dep, visiting, visited)) {
                return true;
            }
        }
        visiting.remove(current);
        return false;
    }

    private Set<ModuleCode> getDirectDependencies(ModuleCode moduleCode) {
        return technicalModuleRegistry.find(moduleCode)
                .map(ModuleDefinition::dependsOnModules)
                .orElse(Set.of());
    }

    private void collectDependencies(ModuleCode moduleCode, Set<ModuleCode> result, Set<ModuleCode> visiting) {
        if (!visiting.add(moduleCode)) {
            return;
        }
        for (ModuleCode dep : getDirectDependencies(moduleCode)) {
            result.add(dep);
            collectDependencies(dep, result, visiting);
        }
        visiting.remove(moduleCode);
    }
}
