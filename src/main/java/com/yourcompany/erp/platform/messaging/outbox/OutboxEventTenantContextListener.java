package com.yourcompany.erp.platform.messaging.outbox;

import com.yourcompany.erp.tenancy.application.TenantRlsSessionManager;
import com.yourcompany.erp.tenancy.context.TenantContext;
import com.yourcompany.erp.tenancy.context.TenantContextHolder;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class OutboxEventTenantContextListener {

    private final TenantRlsSessionManager rlsSessionManager;

    @EventListener
    public void onOutboxEvent(OutboxEventPublisher.TenantAwareDomainEventWrapper wrapper) {
        if (wrapper.tenantId() == null) {
            return;
        }
        try {
            TenantContextHolder.set(TenantContext.of(wrapper.tenantId()));
            rlsSessionManager.applyTenant(wrapper.tenantId(), false);
        } catch (Exception ignored) {
        }
    }
}
