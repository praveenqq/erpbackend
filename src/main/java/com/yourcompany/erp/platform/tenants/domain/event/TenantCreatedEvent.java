package com.yourcompany.erp.platform.tenants.domain.event;

import com.yourcompany.erp.sharedkernel.events.AbstractDomainEvent;

import java.util.UUID;

public class TenantCreatedEvent extends AbstractDomainEvent {

    private final UUID tenantId;
    private final String slug;

    public TenantCreatedEvent(UUID tenantId, String slug) {
        this.tenantId = tenantId;
        this.slug = slug;
    }

    @Override
    public String eventType() {
        return "tenant.created";
    }

    public UUID tenantId() { return tenantId; }
    public String slug() { return slug; }
}
