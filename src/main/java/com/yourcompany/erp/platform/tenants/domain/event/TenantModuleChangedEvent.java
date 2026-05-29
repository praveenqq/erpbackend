package com.yourcompany.erp.platform.tenants.domain.event;

import com.yourcompany.erp.platform.moduleaccess.domain.ModuleCode;
import com.yourcompany.erp.sharedkernel.events.AbstractDomainEvent;

import java.util.UUID;

public class TenantModuleChangedEvent extends AbstractDomainEvent {

    private final UUID tenantId;
    private final ModuleCode moduleCode;
    private final boolean enabled;
    private final boolean enterpriseOverride;
    private final String reason;

    public TenantModuleChangedEvent(UUID tenantId, ModuleCode moduleCode, boolean enabled,
                                    boolean enterpriseOverride, String reason) {
        this.tenantId = tenantId;
        this.moduleCode = moduleCode;
        this.enabled = enabled;
        this.enterpriseOverride = enterpriseOverride;
        this.reason = reason;
    }

    @Override
    public String eventType() {
        return enabled ? "tenant.module_enabled" : "tenant.module_disabled";
    }

    public UUID tenantId() { return tenantId; }
    public ModuleCode moduleCode() { return moduleCode; }
    public boolean enabled() { return enabled; }
    public boolean enterpriseOverride() { return enterpriseOverride; }
    public String reason() { return reason; }
}
