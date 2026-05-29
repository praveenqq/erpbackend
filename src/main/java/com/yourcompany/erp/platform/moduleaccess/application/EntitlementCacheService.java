package com.yourcompany.erp.platform.moduleaccess.application;

import com.yourcompany.erp.platform.moduleaccess.domain.EntitlementDecision;
import com.yourcompany.erp.platform.moduleaccess.domain.ModuleCode;
import com.yourcompany.erp.platform.moduleaccess.infrastructure.persistence.TenantModuleEntitlementJpaEntity;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class EntitlementCacheService {

    private static final long TTL_SECONDS = 120;

    private final Map<String, CachedEntitlements> tenantEntitlements = new ConcurrentHashMap<>();
    private final Map<String, CachedDecision> decisions = new ConcurrentHashMap<>();

    public List<TenantModuleEntitlementJpaEntity> getEntitlements(UUID tenantId,
                                                                  EntitlementLoader loader) {
        String key = tenantId.toString();
        CachedEntitlements cached = tenantEntitlements.get(key);
        if (cached != null && !cached.isExpired()) {
            return cached.entitlements();
        }
        List<TenantModuleEntitlementJpaEntity> loaded = loader.load();
        tenantEntitlements.put(key, new CachedEntitlements(loaded, Instant.now().plusSeconds(TTL_SECONDS)));
        return loaded;
    }

    public EntitlementDecision getDecision(UUID tenantId, ModuleCode moduleCode, DecisionLoader loader) {
        String key = tenantId + ":" + moduleCode;
        CachedDecision cached = decisions.get(key);
        if (cached != null && !cached.isExpired()) {
            return cached.decision();
        }
        EntitlementDecision decision = loader.load();
        decisions.put(key, new CachedDecision(decision, Instant.now().plusSeconds(TTL_SECONDS)));
        return decision;
    }

    public void invalidateTenant(UUID tenantId) {
        String prefix = tenantId.toString();
        tenantEntitlements.remove(prefix);
        decisions.keySet().removeIf(k -> k.startsWith(prefix + ":"));
    }

    @FunctionalInterface
    public interface EntitlementLoader {
        List<TenantModuleEntitlementJpaEntity> load();
    }

    @FunctionalInterface
    public interface DecisionLoader {
        EntitlementDecision load();
    }

    private record CachedEntitlements(List<TenantModuleEntitlementJpaEntity> entitlements, Instant expiresAt) {
        boolean isExpired() {
            return Instant.now().isAfter(expiresAt);
        }
    }

    private record CachedDecision(EntitlementDecision decision, Instant expiresAt) {
        boolean isExpired() {
            return Instant.now().isAfter(expiresAt);
        }
    }
}
