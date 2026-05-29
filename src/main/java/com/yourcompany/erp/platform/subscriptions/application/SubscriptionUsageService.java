package com.yourcompany.erp.platform.subscriptions.application;

import com.yourcompany.erp.common.exception.BusinessException;
import com.yourcompany.erp.platform.subscriptions.domain.event.SubscriptionLifecycleEvent;
import com.yourcompany.erp.platform.subscriptions.infrastructure.persistence.SubscriptionPersistence;
import com.yourcompany.erp.platform.subscriptions.infrastructure.persistence.TenantUsageCounterJpaEntity;
import com.yourcompany.erp.platform.subscriptions.infrastructure.persistence.TenantUsageCounterRepository;
import com.yourcompany.erp.platform.subscriptions.infrastructure.persistence.TenantUsageEventJpaEntity;
import com.yourcompany.erp.platform.subscriptions.infrastructure.persistence.TenantUsageEventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SubscriptionUsageService {

    private final TenantUsageCounterRepository counterRepository;
    private final TenantUsageEventRepository eventRepository;
    private final SubscriptionLimitService limitService;
    private final SubscriptionPersistence subscriptionPersistence;
    private final SubscriptionLifecycleNotifier lifecycleNotifier;

    @Transactional
    public void recordUsage(UUID tenantId, String counterCode, long delta, String eventType) {
        String periodKey = currentPeriodKey();
        TenantUsageCounterJpaEntity counter = counterRepository
                .findByTenantIdAndCounterCodeAndPeriodKey(tenantId, counterCode, periodKey)
                .orElseGet(() -> {
                    TenantUsageCounterJpaEntity c = new TenantUsageCounterJpaEntity();
                    c.setTenantId(tenantId);
                    c.setCounterCode(counterCode);
                    c.setPeriodKey(periodKey);
                    c.setCurrentValue(0);
                    c.setLimitValue(limitService.getLimit(tenantId, counterCode));
                    return c;
                });
        counter.setCurrentValue(counter.getCurrentValue() + delta);
        counter.setLimitValue(limitService.getLimit(tenantId, counterCode));
        counterRepository.save(counter);

        TenantUsageEventJpaEntity event = new TenantUsageEventJpaEntity();
        event.setTenantId(tenantId);
        event.setEventType(eventType);
        event.setDelta(delta);
        eventRepository.save(event);
    }

    @Transactional(readOnly = true)
    public void assertUnderLimit(UUID tenantId, String counterCode, long limit) {
        long current = getCurrentValue(tenantId, counterCode);
        if (limit != Long.MAX_VALUE && current >= limit) {
            subscriptionPersistence.findCurrentByTenantId(tenantId).ifPresent(sub ->
                    lifecycleNotifier.notifyLifecycle(sub.getId(), tenantId, "LIMIT_EXCEEDED", null,
                            counterCode, String.valueOf(current), null,
                            SubscriptionLifecycleEvent.limitExceeded(sub.getId(), tenantId)));
            throw new BusinessException("SUBSCRIPTION_LIMIT_EXCEEDED",
                    "Limit exceeded for " + counterCode + " (" + current + "/" + limit + ")");
        }
    }

    @Transactional(readOnly = true)
    public void assertWithinTenantLimit(UUID tenantId, String counterCode) {
        assertUnderLimit(tenantId, counterCode, limitService.getLimit(tenantId, counterCode));
    }

    @Transactional(readOnly = true)
    public List<UsageCounterSnapshot> getUsage(UUID tenantId) {
        String periodKey = currentPeriodKey();
        Map<String, Long> limits = limitService.getLimitsForTenant(tenantId);
        List<UsageCounterSnapshot> snapshots = new ArrayList<>();
        for (Map.Entry<String, Long> entry : limits.entrySet()) {
            long current = getCurrentValue(tenantId, entry.getKey());
            snapshots.add(new UsageCounterSnapshot(entry.getKey(), current, entry.getValue(), periodKey));
        }
        counterRepository.findByTenantIdAndPeriodKey(tenantId, periodKey).forEach(counter -> {
            if (!limits.containsKey(counter.getCounterCode())) {
                snapshots.add(new UsageCounterSnapshot(counter.getCounterCode(), counter.getCurrentValue(),
                        counter.getLimitValue() != null ? counter.getLimitValue() : Long.MAX_VALUE, periodKey));
            }
        });
        return snapshots;
    }

    @Transactional
    public void resetMonthlyCounters() {
        // Monthly counters use period keys; old periods remain for history.
        // No destructive reset required — new period_key auto-creates fresh counters.
    }

    private long getCurrentValue(UUID tenantId, String counterCode) {
        return counterRepository
                .findByTenantIdAndCounterCodeAndPeriodKey(tenantId, counterCode, currentPeriodKey())
                .map(TenantUsageCounterJpaEntity::getCurrentValue)
                .orElse(0L);
    }

    private String currentPeriodKey() {
        return YearMonth.now().toString();
    }

    public record UsageCounterSnapshot(String counterCode, long currentValue, long limitValue, String periodKey) {
    }
}
