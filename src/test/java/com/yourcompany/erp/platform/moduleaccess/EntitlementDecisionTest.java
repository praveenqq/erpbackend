package com.yourcompany.erp.platform.moduleaccess;

import com.yourcompany.erp.platform.moduleaccess.domain.EntitlementDecision;
import com.yourcompany.erp.platform.moduleaccess.domain.EntitlementDenyReason;
import com.yourcompany.erp.platform.moduleaccess.domain.ModuleCode;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class EntitlementDecisionTest {

    @Test
    void allowDecisionIsAllowed() {
        UUID tenantId = UUID.randomUUID();
        EntitlementDecision decision = EntitlementDecision.allow(tenantId, ModuleCode.HCM,
                com.yourcompany.erp.platform.moduleaccess.domain.ModuleAccessStatus.ENABLED,
                com.yourcompany.erp.platform.moduleaccess.domain.AccessMode.FULL_ACCESS, "ACTIVE");
        assertTrue(decision.allowed());
        assertEquals(EntitlementDenyReason.ALLOWED, decision.reasonCode());
    }

    @Test
    void denyDecisionCarriesReason() {
        UUID tenantId = UUID.randomUUID();
        EntitlementDecision decision = EntitlementDecision.deny(
                EntitlementDenyReason.MODULE_NOT_ENABLED, "blocked", tenantId, ModuleCode.PAYROLL,
                null, "ACTIVE", null, List.of(), List.of());
        assertFalse(decision.allowed());
        assertEquals(EntitlementDenyReason.MODULE_NOT_ENABLED, decision.reasonCode());
    }
}
