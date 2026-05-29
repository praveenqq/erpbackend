package com.yourcompany.erp.platform.tenants.domain.event;

import com.yourcompany.erp.sharedkernel.events.AbstractDomainEvent;

import java.util.UUID;

public class TenantProvisioningStartedEvent extends AbstractDomainEvent {

    private final UUID tenantId;

    public TenantProvisioningStartedEvent(UUID tenantId) {
        this.tenantId = tenantId;
    }

    @Override
    public String eventType() {
        return "tenant.provisioning_started";
    }

    public UUID tenantId() { return tenantId; }
}
