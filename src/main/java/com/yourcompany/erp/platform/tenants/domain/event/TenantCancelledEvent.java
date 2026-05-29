package com.yourcompany.erp.platform.tenants.domain.event;

import com.yourcompany.erp.sharedkernel.events.AbstractDomainEvent;

import java.util.UUID;

public class TenantCancelledEvent extends AbstractDomainEvent {

    private final UUID tenantId;
    private final String reason;

    public TenantCancelledEvent(UUID tenantId, String reason) {
        this.tenantId = tenantId;
        this.reason = reason;
    }

    @Override
    public String eventType() {
        return "tenant.cancelled";
    }

    public UUID tenantId() { return tenantId; }
    public String reason() { return reason; }
}
