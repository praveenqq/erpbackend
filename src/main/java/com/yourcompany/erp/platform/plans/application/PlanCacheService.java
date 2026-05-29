package com.yourcompany.erp.platform.plans.application;

import com.yourcompany.erp.platform.plans.application.PlanSnapshot;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class PlanCacheService {

    private final Map<UUID, PlanSnapshot> byVersionId = new ConcurrentHashMap<>();
    private final Map<String, PlanSnapshot> activeByCode = new ConcurrentHashMap<>();

    public void put(PlanSnapshot snapshot) {
        if (snapshot.planVersionId() != null) {
            byVersionId.put(snapshot.planVersionId(), snapshot);
        }
        activeByCode.put(snapshot.planCode(), snapshot);
    }

    public PlanSnapshot getByVersionId(UUID planVersionId) {
        return byVersionId.get(planVersionId);
    }

    public PlanSnapshot getActiveByCode(String planCode) {
        return activeByCode.get(planCode);
    }

    public void invalidatePlan(UUID planId, String planCode) {
        byVersionId.entrySet().removeIf(e -> planId.equals(e.getValue().planId()));
        if (planCode != null) {
            activeByCode.remove(planCode);
        }
    }
}
