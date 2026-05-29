package com.yourcompany.erp.platform.audit.application;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.yourcompany.erp.platform.audit.infrastructure.persistence.AuditLogJpaEntity;
import com.yourcompany.erp.platform.audit.infrastructure.persistence.AuditLogRepository;
import com.yourcompany.erp.platform.tenants.domain.event.TenantActivatedEvent;
import com.yourcompany.erp.platform.tenants.domain.event.TenantArchivedEvent;
import com.yourcompany.erp.platform.tenants.domain.event.TenantCancelledEvent;
import com.yourcompany.erp.platform.tenants.domain.event.TenantCreatedEvent;
import com.yourcompany.erp.platform.tenants.domain.event.TenantModuleChangedEvent;
import com.yourcompany.erp.platform.tenants.domain.event.TenantProfileUpdatedEvent;
import com.yourcompany.erp.platform.tenants.domain.event.TenantProvisioningCompletedEvent;
import com.yourcompany.erp.platform.tenants.domain.event.TenantProvisioningStartedEvent;
import com.yourcompany.erp.platform.tenants.domain.event.TenantResumedEvent;
import com.yourcompany.erp.platform.tenants.domain.event.TenantSuspendedEvent;
import com.yourcompany.erp.security.currentuser.CurrentUserProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class TenantLifecycleAuditHandler {

    private final AuditLogRepository auditLogRepository;
    private final CurrentUserProvider currentUserProvider;
    private final ObjectMapper objectMapper;

    @EventListener
    @Transactional
    public void onTenantCreated(TenantCreatedEvent event) {
        write(event.tenantId(), "TENANT_CREATED", event.slug());
    }

    @EventListener
    @Transactional
    public void onProvisioningStarted(TenantProvisioningStartedEvent event) {
        write(event.tenantId(), "TENANT_PROVISIONING_STARTED", null);
    }

    @EventListener
    @Transactional
    public void onProvisioningCompleted(TenantProvisioningCompletedEvent event) {
        write(event.tenantId(), "TENANT_PROVISIONING_COMPLETED", null);
    }

    @EventListener
    @Transactional
    public void onActivated(TenantActivatedEvent event) {
        write(event.tenantId(), "TENANT_ACTIVATED", null);
    }

    @EventListener
    @Transactional
    public void onSuspended(TenantSuspendedEvent event) {
        write(event.tenantId(), "TENANT_SUSPENDED", event.reason());
    }

    @EventListener
    @Transactional
    public void onResumed(TenantResumedEvent event) {
        write(event.tenantId(), "TENANT_RESUMED", null);
    }

    @EventListener
    @Transactional
    public void onCancelled(TenantCancelledEvent event) {
        write(event.tenantId(), "TENANT_CANCELLED", event.reason());
    }

    @EventListener
    @Transactional
    public void onArchived(TenantArchivedEvent event) {
        write(event.tenantId(), "TENANT_ARCHIVED", null);
    }

    @EventListener
    @Transactional
    public void onProfileUpdated(TenantProfileUpdatedEvent event) {
        write(event.tenantId(), "TENANT_UPDATED", null);
    }

    @EventListener
    @Transactional
    public void onModuleChanged(TenantModuleChangedEvent event) {
        String action = event.enabled() ? "TENANT_MODULE_ENABLED" : "TENANT_MODULE_DISABLED";
        write(event.tenantId(), action, event.reason());
    }

    private void write(UUID tenantId, String action, String reason) {
        record(tenantId, currentUserProvider.getCurrentUser().map(u -> u.userId()).orElse(null),
                action, null, reason);
    }

    public void record(UUID tenantId, UUID userId, String action, String detail, String reason) {
        AuditLogJpaEntity log = new AuditLogJpaEntity();
        log.setTenantId(tenantId);
        log.setUserId(userId);
        log.setAction(action);
        log.setEntityType("TENANT");
        log.setEntityId(tenantId);
        try {
            log.setDetails(objectMapper.writeValueAsString(java.util.Map.of(
                    "action", action,
                    "detail", detail != null ? detail : "",
                    "reason", reason != null ? reason : "")));
        } catch (Exception ex) {
            log.setDetails("{\"action\":\"" + action + "\"}");
        }
        auditLogRepository.save(log);
    }
}
