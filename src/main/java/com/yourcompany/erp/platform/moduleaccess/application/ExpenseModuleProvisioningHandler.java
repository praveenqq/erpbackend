package com.yourcompany.erp.platform.moduleaccess.application;

import com.yourcompany.erp.platform.moduleaccess.domain.ModuleCode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@Slf4j
public class ExpenseModuleProvisioningHandler implements ModuleProvisioningHandler {

    @Override
    public ModuleCode moduleCode() {
        return ModuleCode.EXPENSES;
    }

    @Override
    public void provision(UUID tenantId) {
        log.info("Provisioned expense module defaults for tenant {}", tenantId);
    }
}
