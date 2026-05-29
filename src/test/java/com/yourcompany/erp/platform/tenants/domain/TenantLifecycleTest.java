package com.yourcompany.erp.platform.tenants.domain;

import com.yourcompany.erp.common.exception.DomainException;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class TenantLifecycleTest {

    @Test
    void pendingToProvisioningToActive() {
        Tenant tenant = Tenant.createNew(UUID.randomUUID(), "Legal", "Display", "acme", "ACME",
                TenantType.STANDARD, null);
        tenant.startProvisioning();
        assertEquals(TenantStatus.PROVISIONING, tenant.getStatus());
        tenant.markProvisioned();
        tenant.activate();
        assertEquals(TenantStatus.ACTIVE, tenant.getStatus());
    }

    @Test
    void pendingCannotActivateDirectly() {
        Tenant tenant = Tenant.createNew(UUID.randomUUID(), "Legal", "Display", "acme", "ACME",
                TenantType.STANDARD, null);
        assertThrows(DomainException.class, tenant::activate);
    }

    @Test
    void activeSuspendResume() {
        Tenant tenant = activeTenant();
        tenant.suspend("non-payment");
        assertEquals(TenantStatus.SUSPENDED, tenant.getStatus());
        tenant.resume();
        assertEquals(TenantStatus.ACTIVE, tenant.getStatus());
    }

    @Test
    void activeCancelArchive() {
        Tenant tenant = activeTenant();
        tenant.cancel("churn");
        assertEquals(TenantStatus.CANCELLED, tenant.getStatus());
        tenant.archive();
        assertEquals(TenantStatus.ARCHIVED, tenant.getStatus());
    }

    @Test
    void cancelledCannotActivate() {
        Tenant tenant = activeTenant();
        tenant.cancel("churn");
        assertThrows(DomainException.class, tenant::activate);
    }

    @Test
    void archivedIsReadOnly() {
        Tenant tenant = activeTenant();
        tenant.cancel("churn");
        tenant.archive();
        assertThrows(DomainException.class, () -> tenant.updateProfile("X", "Y", null, null,
                null, null, null, null, null, null));
    }

    @Test
    void suspendRequiresReason() {
        Tenant tenant = activeTenant();
        assertThrows(DomainException.class, () -> tenant.suspend("  "));
    }

    private Tenant activeTenant() {
        Tenant tenant = Tenant.createNew(UUID.randomUUID(), "Legal", "Display", "acme", "ACME",
                TenantType.STANDARD, null);
        tenant.startProvisioning();
        tenant.markProvisioned();
        tenant.activate();
        return tenant;
    }
}
