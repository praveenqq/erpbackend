package com.yourcompany.erp.platform.tenants.infrastructure.cache;

import com.yourcompany.erp.platform.tenants.domain.Tenant;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class TenantLookupCache {

    private final ConcurrentHashMap<String, Tenant> bySlug = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, Tenant> byCode = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<UUID, Tenant> byId = new ConcurrentHashMap<>();

    public Optional<Tenant> getBySlug(String slug) {
        return Optional.ofNullable(bySlug.get(slug));
    }

    public Optional<Tenant> getByCode(String code) {
        return Optional.ofNullable(byCode.get(code));
    }

    public Optional<Tenant> getById(UUID id) {
        return Optional.ofNullable(byId.get(id));
    }

    public void put(Tenant tenant) {
        byId.put(tenant.getId(), tenant);
        bySlug.put(tenant.getSlug(), tenant);
        byCode.put(tenant.getCode(), tenant);
    }

    public void invalidate(Tenant tenant) {
        byId.remove(tenant.getId());
        bySlug.remove(tenant.getSlug());
        byCode.remove(tenant.getCode());
    }

    public void invalidateAll() {
        byId.clear();
        bySlug.clear();
        byCode.clear();
    }
}
