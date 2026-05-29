package com.yourcompany.erp.platform.tenants.domain.event;

import com.yourcompany.erp.sharedkernel.events.AbstractDomainEvent;

import java.util.UUID;

public class TenantArchivedEvent extends AbstractDomainEvent {

    private final UUID tenantId;

    public TenantArchivedEvent(UUID tenantId) {
        this.tenantId = tenantId;
    }

    @Override
    public String eventType() {
        return "tenant.archived";
    }

    public UUID tenantId() { return tenantId; }
}
