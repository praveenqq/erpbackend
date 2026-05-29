package com.yourcompany.erp.platform.tenants.domain.event;

import com.yourcompany.erp.sharedkernel.events.AbstractDomainEvent;

import java.util.UUID;

public class TenantProfileUpdatedEvent extends AbstractDomainEvent {

    private final UUID tenantId;

    public TenantProfileUpdatedEvent(UUID tenantId) {
        this.tenantId = tenantId;
    }

    @Override
    public String eventType() {
        return "tenant.profile_updated";
    }

    public UUID tenantId() { return tenantId; }
}
