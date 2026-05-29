package com.yourcompany.erp.platform.subscriptions.application;

import com.yourcompany.erp.platform.subscriptions.domain.SubscriptionStatus;
import com.yourcompany.erp.platform.subscriptions.infrastructure.persistence.SubscriptionJpaEntity;
import com.yourcompany.erp.platform.subscriptions.infrastructure.persistence.SubscriptionMapper;
import com.yourcompany.erp.platform.subscriptions.infrastructure.persistence.SubscriptionPersistence;
import com.yourcompany.erp.platform.subscriptions.infrastructure.persistence.SubscriptionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentRetryService {

    private final SubscriptionRepository subscriptionRepository;
    private final SubscriptionMapper subscriptionMapper;
    private final DunningService dunningService;

    @Transactional
    public void retryFailedPayments() {
        subscriptionRepository.findByStatus(SubscriptionStatus.PAST_DUE).forEach(entity -> {
            log.info("Retry payment for subscription {}", entity.getId());
            // Provider retry would be invoked here; manual billing marks for admin follow-up.
        });
    }
}
