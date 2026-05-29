package com.yourcompany.erp.platform.plans;

import com.yourcompany.erp.platform.plans.domain.Plan;
import com.yourcompany.erp.platform.plans.domain.PlanStatus;
import com.yourcompany.erp.platform.plans.domain.PlanType;
import com.yourcompany.erp.platform.plans.domain.PlanVersion;
import com.yourcompany.erp.platform.plans.domain.PlanVisibility;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class PlanLifecycleTest {

    @Test
    void publishActivatesDraftPlan() {
        Plan plan = Plan.create(java.util.UUID.randomUUID(), "STARTER", "Starter", PlanType.STANDARD, PlanVisibility.PUBLIC);
        assertEquals(PlanStatus.DRAFT, plan.getStatus());
        plan.publish();
        assertEquals(PlanStatus.ACTIVE, plan.getStatus());
        assertTrue(plan.acceptsNewSubscriptions());
    }

    @Test
    void deprecateBlocksNewSubscriptions() {
        Plan plan = Plan.create(java.util.UUID.randomUUID(), "STARTER", "Starter", PlanType.STANDARD, PlanVisibility.PUBLIC);
        plan.publish();
        plan.deprecate();
        assertEquals(PlanStatus.DEPRECATED, plan.getStatus());
        assertFalse(plan.acceptsNewSubscriptions());
    }

    @Test
    void versionPublishSetsEffectiveFrom() {
        PlanVersion version = PlanVersion.create(java.util.UUID.randomUUID(), java.util.UUID.randomUUID(),
                1, "STARTER", "Starter");
        Instant from = Instant.parse("2026-01-01T00:00:00Z");
        version.publish(from);
        assertEquals(PlanStatus.ACTIVE, version.getStatus());
        assertEquals(from, version.getEffectiveFrom());
        assertTrue(version.acceptsNewSubscriptions());
    }
}
