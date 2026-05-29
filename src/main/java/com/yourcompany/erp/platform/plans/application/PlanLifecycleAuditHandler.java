package com.yourcompany.erp.platform.plans.application;

import com.yourcompany.erp.platform.plans.domain.event.PlanCreatedEvent;
import com.yourcompany.erp.platform.plans.domain.event.PlanDeprecatedEvent;
import com.yourcompany.erp.platform.plans.domain.event.PlanEntitlementsChangedEvent;
import com.yourcompany.erp.platform.plans.domain.event.PlanPublishedEvent;
import com.yourcompany.erp.platform.plans.domain.event.PlanVersionCreatedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class PlanLifecycleAuditHandler {

    private final PlanCacheService planCacheService;

    @EventListener
    public void onCreated(PlanCreatedEvent event) {
        planCacheService.invalidatePlan(event.planId(), event.planCode());
    }

    @EventListener
    public void onPublished(PlanPublishedEvent event) {
        planCacheService.invalidatePlan(event.planId(), event.planCode());
    }

    @EventListener
    public void onDeprecated(PlanDeprecatedEvent event) {
        planCacheService.invalidatePlan(event.planId(), event.planCode());
    }

    @EventListener
    public void onVersionCreated(PlanVersionCreatedEvent event) {
        planCacheService.invalidatePlan(event.planId(), null);
    }

    @EventListener
    public void onEntitlementsChanged(PlanEntitlementsChangedEvent event) {
        planCacheService.invalidatePlan(event.planId(), null);
    }
}
