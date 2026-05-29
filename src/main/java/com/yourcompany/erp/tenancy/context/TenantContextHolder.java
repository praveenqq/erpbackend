package com.yourcompany.erp.tenancy.context;

import java.util.Set;
import java.util.UUID;

public final class TenantContextHolder {

    private static final ThreadLocal<TenantContext> CONTEXT = new ThreadLocal<>();

    private TenantContextHolder() {
    }

    public static void set(TenantContext context) {
        CONTEXT.set(context);
    }

    public static TenantContext get() {
        return CONTEXT.get();
    }

    public static UUID tenantId() {
        TenantContext ctx = CONTEXT.get();
        return ctx != null ? ctx.tenantId() : null;
    }

    public static UUID companyId() {
        TenantContext ctx = CONTEXT.get();
        return ctx != null ? ctx.companyId() : null;
    }

    public static UUID userId() {
        TenantContext ctx = CONTEXT.get();
        return ctx != null ? ctx.userId() : null;
    }

    public static boolean isSuperAdminMode() {
        TenantContext ctx = CONTEXT.get();
        return ctx != null && ctx.superAdminMode();
    }

    public static Set<UUID> branchScopeIds() {
        TenantContext ctx = CONTEXT.get();
        return ctx != null ? ctx.branchScopeIds() : Set.of();
    }

    public static void clear() {
        CONTEXT.remove();
    }
}
