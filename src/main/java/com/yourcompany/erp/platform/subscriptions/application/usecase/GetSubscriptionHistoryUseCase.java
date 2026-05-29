package com.yourcompany.erp.platform.subscriptions.application.usecase;

import com.yourcompany.erp.platform.subscriptions.infrastructure.persistence.SubscriptionEventJpaEntity;
import com.yourcompany.erp.platform.subscriptions.infrastructure.persistence.SubscriptionEventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class GetSubscriptionHistoryUseCase {

    private final SubscriptionEventRepository eventRepository;

    @Transactional(readOnly = true)
    public Page<SubscriptionEventJpaEntity> execute(UUID subscriptionId, Pageable pageable) {
        return eventRepository.findBySubscriptionIdOrderByCreatedAtDesc(subscriptionId, pageable);
    }
}
