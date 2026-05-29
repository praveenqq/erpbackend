package com.yourcompany.erp.tenancy.async;

import com.yourcompany.erp.tenancy.application.TenantRlsSessionManager;
import com.yourcompany.erp.tenancy.context.TenantContext;
import com.yourcompany.erp.tenancy.context.TenantContextHolder;
import org.springframework.core.task.TaskDecorator;
import org.springframework.stereotype.Component;

@Component
public class TenantContextTaskDecorator implements TaskDecorator {

    private final TenantRlsSessionManager rlsSessionManager;

    public TenantContextTaskDecorator(TenantRlsSessionManager rlsSessionManager) {
        this.rlsSessionManager = rlsSessionManager;
    }

    @Override
    public Runnable decorate(Runnable runnable) {
        TenantContext captured = TenantContextHolder.get();
        return () -> {
            try {
                if (captured != null) {
                    TenantContextHolder.set(captured);
                    rlsSessionManager.applyTenant(captured.tenantId(), captured.superAdminMode());
                }
                runnable.run();
            } finally {
                rlsSessionManager.clear();
                TenantContextHolder.clear();
            }
        };
    }
}
