package com.yourcompany.erp.platform.superadmin.api;

import com.yourcompany.erp.common.response.ApiResponse;
import com.yourcompany.erp.platform.moduleaccess.application.TechnicalModuleRegistry;
import com.yourcompany.erp.platform.moduleaccess.domain.ModuleCode;
import com.yourcompany.erp.platform.moduleaccess.domain.ModuleDefinition;
import com.yourcompany.erp.security.permission.PermissionCode;
import com.yourcompany.erp.tenancy.annotation.SystemOnly;
import lombok.Builder;
import lombok.RequiredArgsConstructor;
import lombok.Value;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/v1/super-admin/modules/registry")
@RequiredArgsConstructor
@SystemOnly
public class SuperAdminModuleRegistryController {

    private final TechnicalModuleRegistry moduleRegistry;

    @GetMapping
    @PreAuthorize("hasAnyAuthority('" + PermissionCode.SUPER_ADMIN_MODULE_MANAGE + "','"
            + PermissionCode.SUPER_ADMIN_ACCESS + "')")
    public ApiResponse<List<ModuleRegistryEntryResponse>> listRegistry() {
        return ApiResponse.ok(moduleRegistry.allCodes().stream()
                .map(code -> moduleRegistry.find(code).orElseThrow())
                .map(ModuleRegistryEntryResponse::from)
                .toList());
    }

    @Value
    @Builder
    static class ModuleRegistryEntryResponse {
        ModuleCode code;
        String name;
        String moduleType;
        Set<ModuleCode> dependsOnModules;
        Set<String> platformCapabilities;
        boolean core;
        boolean paid;
        boolean enabledByDefault;

        static ModuleRegistryEntryResponse from(ModuleDefinition definition) {
            return ModuleRegistryEntryResponse.builder()
                    .code(definition.code())
                    .name(definition.name())
                    .moduleType(definition.type().name())
                    .dependsOnModules(definition.dependsOnModules())
                    .platformCapabilities(definition.dependsOnPlatformCapabilities())
                    .core(definition.core())
                    .paid(definition.paid())
                    .enabledByDefault(definition.enabledByDefault())
                    .build();
        }
    }
}
