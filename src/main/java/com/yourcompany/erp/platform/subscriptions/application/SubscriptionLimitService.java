package com.yourcompany.erp.platform.subscriptions.application;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.yourcompany.erp.platform.subscriptions.domain.Subscription;
import com.yourcompany.erp.platform.subscriptions.infrastructure.persistence.SubscriptionLimitJpaEntity;
import com.yourcompany.erp.platform.subscriptions.infrastructure.persistence.SubscriptionLimitRepository;
import com.yourcompany.erp.platform.subscriptions.infrastructure.persistence.SubscriptionPersistence;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SubscriptionLimitService {

    private final SubscriptionLimitRepository limitRepository;
    private final SubscriptionPersistence subscriptionPersistence;
    private final ObjectMapper objectMapper;

    @Transactional(readOnly = true)
    public Map<String, Long> getLimitsForTenant(UUID tenantId) {
        return subscriptionPersistence.findCurrentByTenantId(tenantId)
                .map(this::getLimits)
                .orElse(Map.of());
    }

    @Transactional(readOnly = true)
    public long getLimit(UUID tenantId, String limitCode) {
        return getLimitsForTenant(tenantId).getOrDefault(limitCode, Long.MAX_VALUE);
    }

    @Transactional(readOnly = true)
    public Map<String, Long> getLimits(Subscription subscription) {
        Map<String, Long> limits = new HashMap<>();
        limitRepository.findBySubscriptionId(subscription.getId())
                .forEach(row -> limits.put(row.getLimitCode(), row.getLimitValue()));
        if (limits.isEmpty()) {
            limits.putAll(parseSnapshot(subscription.getLimitsSnapshotJson()));
        }
        return limits;
    }

    @Transactional
    public void syncLimitsFromSnapshot(Subscription subscription) {
        Map<String, Long> limits = parseSnapshot(subscription.getLimitsSnapshotJson());
        for (Map.Entry<String, Long> entry : limits.entrySet()) {
            SubscriptionLimitJpaEntity row = limitRepository
                    .findBySubscriptionIdAndLimitCode(subscription.getId(), entry.getKey())
                    .orElseGet(() -> {
                        SubscriptionLimitJpaEntity created = new SubscriptionLimitJpaEntity();
                        created.setSubscriptionId(subscription.getId());
                        created.setLimitCode(entry.getKey());
                        return created;
                    });
            row.setLimitValue(entry.getValue());
            limitRepository.save(row);
        }
    }

    @Transactional
    public void increaseLimit(UUID subscriptionId, String limitCode, long delta) {
        SubscriptionLimitJpaEntity row = limitRepository
                .findBySubscriptionIdAndLimitCode(subscriptionId, limitCode)
                .orElseGet(() -> {
                    SubscriptionLimitJpaEntity created = new SubscriptionLimitJpaEntity();
                    created.setSubscriptionId(subscriptionId);
                    created.setLimitCode(limitCode);
                    created.setLimitValue(0);
                    return created;
                });
        row.setLimitValue(row.getLimitValue() + delta);
        limitRepository.save(row);
    }

    @Transactional
    public void decreaseLimit(UUID subscriptionId, String limitCode, long delta) {
        limitRepository.findBySubscriptionIdAndLimitCode(subscriptionId, limitCode).ifPresent(row -> {
            row.setLimitValue(Math.max(0, row.getLimitValue() - delta));
            limitRepository.save(row);
        });
    }

    private Map<String, Long> parseSnapshot(String json) {
        try {
            Map<String, Long> parsed = objectMapper.readValue(json, new TypeReference<>() { });
            return parsed != null ? parsed : Map.of();
        } catch (Exception ex) {
            return Map.of();
        }
    }
}
