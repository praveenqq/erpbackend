package com.yourcompany.erp.platform.tenants.domain.event;

import com.yourcompany.erp.sharedkernel.events.AbstractDomainEvent;

import java.util.UUID;

public class TenantSuspendedEvent extends AbstractDomainEvent {

    private final UUID tenantId;
    private final String reason;

    public TenantSuspendedEvent(UUID tenantId, String reason) {
        this.tenantId = tenantId;
        this.reason = reason;
    }

    @Override
    public String eventType() {
        return "tenant.suspended";
    }

    public UUID tenantId() { return tenantId; }
    public String reason() { return reason; }
}
