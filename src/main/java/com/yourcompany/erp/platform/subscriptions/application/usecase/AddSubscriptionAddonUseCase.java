package com.yourcompany.erp.platform.subscriptions.application.usecase;

import com.yourcompany.erp.platform.subscriptions.application.SubscriptionAddonService;
import com.yourcompany.erp.platform.subscriptions.infrastructure.persistence.SubscriptionAddonJpaEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class AddSubscriptionAddonUseCase {

    private final SubscriptionAddonService addonService;

    @Transactional
    public SubscriptionAddonJpaEntity execute(UUID subscriptionId, String addonCode, String name,
                                            String moduleCode, int quantity, UUID actorId) {
        return addonService.addAddon(subscriptionId, addonCode, name, moduleCode, quantity, actorId);
    }
}
