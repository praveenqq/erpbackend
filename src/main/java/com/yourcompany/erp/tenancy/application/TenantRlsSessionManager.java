package com.yourcompany.erp.tenancy.application;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@Slf4j
public class TenantRlsSessionManager {

    @PersistenceContext
    private EntityManager entityManager;

    public void applyTenant(UUID tenantId, boolean superAdminMode) {
        if (tenantId == null) {
            return;
        }
        try {
            if (superAdminMode) {
                entityManager.createNativeQuery("SELECT set_config('app.bypass_rls', 'true', true)")
                        .getSingleResult();
            } else {
                entityManager.createNativeQuery("SELECT set_config('app.tenant_id', :tid, true)")
                        .setParameter("tid", tenantId.toString())
                        .getSingleResult();
                entityManager.createNativeQuery("SELECT set_config('app.bypass_rls', 'false', true)")
                        .getSingleResult();
            }
        } catch (Exception ex) {
            log.debug("RLS session config skipped (non-PostgreSQL test profile): {}", ex.getMessage());
        }
    }

    public void bypassRls() {
        try {
            entityManager.createNativeQuery("SELECT set_config('app.bypass_rls', 'true', true)")
                    .getSingleResult();
        } catch (Exception ex) {
            log.debug("RLS bypass skipped: {}", ex.getMessage());
        }
    }

    public void clear() {
        try {
            entityManager.createNativeQuery("SELECT set_config('app.tenant_id', '', true)")
                    .getSingleResult();
            entityManager.createNativeQuery("SELECT set_config('app.bypass_rls', 'false', true)")
                    .getSingleResult();
        } catch (Exception ignored) {
        }
    }
}
