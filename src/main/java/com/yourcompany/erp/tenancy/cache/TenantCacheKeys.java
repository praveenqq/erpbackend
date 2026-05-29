package com.yourcompany.erp.tenancy.cache;

import java.util.UUID;

public final class TenantCacheKeys {

    private TenantCacheKeys() {
    }

    public static String key(UUID tenantId, String module, String suffix) {
        return "tenant:" + tenantId + ":" + module + ":" + suffix;
    }
}
