package com.yourcompany.erp.platform.subscriptions.application;

import com.yourcompany.erp.common.exception.BusinessException;
import com.yourcompany.erp.platform.subscriptions.infrastructure.persistence.TenantUsageCounterJpaEntity;
import com.yourcompany.erp.platform.subscriptions.infrastructure.persistence.TenantUsageCounterRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SubscriptionUsageServiceTest {

    @Mock
    private TenantUsageCounterRepository counterRepository;
    @Mock
    private SubscriptionLimitService limitService;
    @Mock
    private com.yourcompany.erp.platform.subscriptions.infrastructure.persistence.SubscriptionPersistence subscriptionPersistence;
    @Mock
    private SubscriptionLifecycleNotifier lifecycleNotifier;

    @InjectMocks
    private SubscriptionUsageService usageService;

    @Test
    void blocksWhenLimitReached() {
        UUID tenantId = UUID.randomUUID();
        when(limitService.getLimit(tenantId, "MAX_USERS")).thenReturn(1L);
        TenantUsageCounterJpaEntity counter = new TenantUsageCounterJpaEntity();
        counter.setCurrentValue(1L);
        when(counterRepository.findByTenantIdAndCounterCodeAndPeriodKey(eq(tenantId), eq("MAX_USERS"), anyString()))
                .thenReturn(Optional.of(counter));

        assertThrows(BusinessException.class,
                () -> usageService.assertWithinTenantLimit(tenantId, "MAX_USERS"));
    }
}
