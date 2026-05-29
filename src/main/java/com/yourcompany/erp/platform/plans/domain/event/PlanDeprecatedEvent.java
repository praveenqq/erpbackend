package com.yourcompany.erp.platform.plans.domain.event;

import com.yourcompany.erp.sharedkernel.events.AbstractDomainEvent;

import java.util.UUID;

public class PlanDeprecatedEvent extends AbstractDomainEvent {

    private final UUID planId;
    private final String planCode;

    public PlanDeprecatedEvent(UUID planId, String planCode) {
        this.planId = planId;
        this.planCode = planCode;
    }

    @Override
    public String eventType() {
        return "plan.deprecated";
    }

    public UUID planId() { return planId; }
    public String planCode() { return planCode; }
}
