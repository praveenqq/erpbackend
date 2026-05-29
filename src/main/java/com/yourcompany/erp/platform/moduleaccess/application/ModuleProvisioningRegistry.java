package com.yourcompany.erp.platform.moduleaccess.application;

import com.yourcompany.erp.platform.moduleaccess.domain.ModuleCode;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class ModuleProvisioningRegistry {

    private final Map<ModuleCode, ModuleProvisioningHandler> handlers;

    public ModuleProvisioningRegistry(List<ModuleProvisioningHandler> handlerList) {
        this.handlers = handlerList.stream()
                .collect(Collectors.toMap(ModuleProvisioningHandler::moduleCode, Function.identity()));
    }

    public void provision(UUID tenantId, ModuleCode moduleCode) {
        find(moduleCode).ifPresent(h -> h.provision(tenantId));
    }

    public void deprovision(UUID tenantId, ModuleCode moduleCode) {
        find(moduleCode).ifPresent(h -> h.deprovision(tenantId));
    }

    public Optional<ModuleProvisioningHandler> find(ModuleCode moduleCode) {
        return Optional.ofNullable(handlers.get(moduleCode));
    }
}
