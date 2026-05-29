package com.yourcompany.erp.platform.plans.domain.event;

import com.yourcompany.erp.sharedkernel.events.AbstractDomainEvent;

import java.util.UUID;

public class PlanEntitlementsChangedEvent extends AbstractDomainEvent {

    private final UUID planId;
    private final UUID planVersionId;

    public PlanEntitlementsChangedEvent(UUID planId, UUID planVersionId) {
        this.planId = planId;
        this.planVersionId = planVersionId;
    }

    @Override
    public String eventType() {
        return "plan.entitlements.changed";
    }

    public UUID planId() { return planId; }
    public UUID planVersionId() { return planVersionId; }
}
