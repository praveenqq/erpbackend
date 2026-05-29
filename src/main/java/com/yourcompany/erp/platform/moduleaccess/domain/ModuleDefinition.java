package com.yourcompany.erp.platform.moduleaccess.domain;

import java.util.Set;

public record ModuleDefinition(
        ModuleCode code,
        String name,
        ModuleType type,
        Set<ModuleCode> dependsOnModules,
        Set<String> dependsOnPlatformCapabilities,
        boolean core,
        boolean paid,
        boolean enabledByDefault) {
}
