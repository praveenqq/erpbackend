package com.yourcompany.erp.platform.plans.domain.event;

import com.yourcompany.erp.sharedkernel.events.AbstractDomainEvent;

import java.util.UUID;

public class PlanPublishedEvent extends AbstractDomainEvent {

    private final UUID planId;
    private final UUID planVersionId;
    private final String planCode;

    public PlanPublishedEvent(UUID planId, UUID planVersionId, String planCode) {
        this.planId = planId;
        this.planVersionId = planVersionId;
        this.planCode = planCode;
    }

    @Override
    public String eventType() {
        return "plan.published";
    }

    public UUID planId() { return planId; }
    public UUID planVersionId() { return planVersionId; }
    public String planCode() { return planCode; }
}
