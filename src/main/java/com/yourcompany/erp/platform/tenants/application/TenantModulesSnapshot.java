package com.yourcompany.erp.platform.tenants.application;

import com.yourcompany.erp.platform.moduleaccess.domain.ModuleCode;

import java.util.List;
import java.util.UUID;

public record TenantModulesSnapshot(UUID tenantId, List<ModuleCode> enabledModules) {
}
