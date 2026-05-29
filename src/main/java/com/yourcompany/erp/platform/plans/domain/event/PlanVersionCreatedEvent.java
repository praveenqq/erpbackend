package com.yourcompany.erp.platform.plans.domain.event;

import com.yourcompany.erp.sharedkernel.events.AbstractDomainEvent;

import java.util.UUID;

public class PlanVersionCreatedEvent extends AbstractDomainEvent {

    private final UUID planId;
    private final UUID planVersionId;
    private final int version;

    public PlanVersionCreatedEvent(UUID planId, UUID planVersionId, int version) {
        this.planId = planId;
        this.planVersionId = planVersionId;
        this.version = version;
    }

    @Override
    public String eventType() {
        return "plan.version.created";
    }

    public UUID planId() { return planId; }
    public UUID planVersionId() { return planVersionId; }
    public int version() { return version; }
}
