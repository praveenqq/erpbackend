package com.yourcompany.erp.platform.subscriptions.application.usecase;

import com.yourcompany.erp.platform.subscriptions.application.SubscriptionAddonService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class RemoveSubscriptionAddonUseCase {

    private final SubscriptionAddonService addonService;

    @Transactional
    public void execute(UUID subscriptionId, UUID addonId, UUID actorId) {
        addonService.removeAddon(subscriptionId, addonId, actorId);
    }
}
