package com.yourcompany.erp.platform.tenants.domain.event;

import com.yourcompany.erp.sharedkernel.events.AbstractDomainEvent;

import java.util.UUID;

public class TenantProvisioningCompletedEvent extends AbstractDomainEvent {

    private final UUID tenantId;

    public TenantProvisioningCompletedEvent(UUID tenantId) {
        this.tenantId = tenantId;
    }

    @Override
    public String eventType() {
        return "tenant.provisioning_completed";
    }

    public UUID tenantId() { return tenantId; }
}
