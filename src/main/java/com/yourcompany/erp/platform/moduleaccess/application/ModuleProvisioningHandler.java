package com.yourcompany.erp.platform.moduleaccess.application;

import com.yourcompany.erp.platform.moduleaccess.domain.ModuleCode;

import java.util.UUID;

public interface ModuleProvisioningHandler {

    ModuleCode moduleCode();

    void provision(UUID tenantId);

    default void deprovision(UUID tenantId) {
    }
}
