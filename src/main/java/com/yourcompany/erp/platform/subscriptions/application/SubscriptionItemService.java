package com.yourcompany.erp.platform.subscriptions.application;

import com.yourcompany.erp.platform.subscriptions.infrastructure.persistence.SubscriptionItemJpaEntity;
import com.yourcompany.erp.platform.subscriptions.infrastructure.persistence.SubscriptionItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SubscriptionItemService {

    private final SubscriptionItemRepository itemRepository;

    @Transactional(readOnly = true)
    public List<SubscriptionItemJpaEntity> listActiveItems(UUID subscriptionId) {
        return itemRepository.findBySubscriptionIdAndStatus(subscriptionId, "ACTIVE");
    }
}
