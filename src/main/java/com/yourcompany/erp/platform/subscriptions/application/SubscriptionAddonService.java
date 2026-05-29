package com.yourcompany.erp.platform.subscriptions.application;

import com.yourcompany.erp.common.exception.BusinessException;
import com.yourcompany.erp.common.exception.ResourceNotFoundException;
import com.yourcompany.erp.platform.subscriptions.domain.Subscription;
import com.yourcompany.erp.platform.subscriptions.domain.SubscriptionItemType;
import com.yourcompany.erp.platform.subscriptions.domain.UsageCounterCode;
import com.yourcompany.erp.platform.subscriptions.domain.event.SubscriptionLifecycleEvent;
import com.yourcompany.erp.platform.subscriptions.infrastructure.persistence.SubscriptionAddonJpaEntity;
import com.yourcompany.erp.platform.subscriptions.infrastructure.persistence.SubscriptionAddonRepository;
import com.yourcompany.erp.platform.subscriptions.infrastructure.persistence.SubscriptionItemJpaEntity;
import com.yourcompany.erp.platform.subscriptions.infrastructure.persistence.SubscriptionItemRepository;
import com.yourcompany.erp.platform.subscriptions.infrastructure.persistence.SubscriptionPersistence;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SubscriptionAddonService {

    private final SubscriptionAddonRepository addonRepository;
    private final SubscriptionItemRepository itemRepository;
    private final SubscriptionPersistence subscriptionPersistence;
    private final SubscriptionEntitlementSyncService entitlementSyncService;
    private final SubscriptionLimitService limitService;
    private final SubscriptionLifecycleNotifier lifecycleNotifier;

    @Transactional
    public SubscriptionAddonJpaEntity addAddon(UUID subscriptionId, String addonCode, String name,
                                               String moduleCode, int quantity, UUID actorId) {
        Subscription sub = subscriptionPersistence.getByIdForUpdate(subscriptionId);
        if (addonRepository.findBySubscriptionIdAndAddonCode(subscriptionId, addonCode).isPresent()) {
            throw new BusinessException("ADDON_EXISTS", "Add-on already active: " + addonCode);
        }
        SubscriptionAddonJpaEntity addon = new SubscriptionAddonJpaEntity();
        addon.setSubscriptionId(subscriptionId);
        addon.setAddonCode(addonCode);
        addon.setName(name);
        addon.setModuleCode(moduleCode);
        addon.setQuantity(quantity);
        addon.setStatus("ACTIVE");
        addonRepository.save(addon);

        SubscriptionItemJpaEntity item = new SubscriptionItemJpaEntity();
        item.setSubscriptionId(subscriptionId);
        item.setTenantId(sub.getTenantId());
        item.setItemType(resolveItemType(moduleCode).name());
        item.setItemCode(addonCode);
        item.setName(name);
        item.setQuantity(quantity);
        item.setUnitPrice(BigDecimal.ZERO);
        item.setCurrency(sub.getCurrency());
        item.setStatus("ACTIVE");
        itemRepository.save(item);

        applyAddonLimits(sub, moduleCode, quantity);
        entitlementSyncService.syncFromSubscription(sub);
        lifecycleNotifier.notifyLifecycle(subscriptionId, sub.getTenantId(), "ADDON_ADDED", actorId,
                null, addonCode, null, SubscriptionLifecycleEvent.addonAdded(subscriptionId, sub.getTenantId()));
        return addon;
    }

    @Transactional
    public void removeAddon(UUID subscriptionId, UUID addonId, UUID actorId) {
        Subscription sub = subscriptionPersistence.getByIdForUpdate(subscriptionId);
        SubscriptionAddonJpaEntity addon = addonRepository.findById(addonId)
                .filter(a -> a.getSubscriptionId().equals(subscriptionId))
                .orElseThrow(() -> new ResourceNotFoundException("SubscriptionAddon", addonId));
        addon.setStatus("REMOVED");
        addon.setUpdatedAt(Instant.now());
        addonRepository.save(addon);

        itemRepository.findBySubscriptionIdAndStatus(subscriptionId, "ACTIVE").stream()
                .filter(i -> i.getItemCode().equals(addon.getAddonCode()))
                .forEach(item -> {
                    item.setStatus("REMOVED");
                    item.setUpdatedAt(Instant.now());
                    itemRepository.save(item);
                });

        reverseAddonLimits(sub, addon.getModuleCode(), addon.getQuantity());
        entitlementSyncService.syncFromSubscription(sub);
        lifecycleNotifier.notifyLifecycle(subscriptionId, sub.getTenantId(), "ADDON_REMOVED", actorId,
                addon.getAddonCode(), null, null,
                SubscriptionLifecycleEvent.addonRemoved(subscriptionId, sub.getTenantId()));
    }

    @Transactional(readOnly = true)
    public java.util.List<SubscriptionAddonJpaEntity> listActive(UUID subscriptionId) {
        return addonRepository.findBySubscriptionIdAndStatus(subscriptionId, "ACTIVE");
    }

    private void applyAddonLimits(Subscription sub, String moduleCode, int quantity) {
        if (moduleCode == null) {
            return;
        }
        if (moduleCode.contains("USER")) {
            limitService.increaseLimit(sub.getId(), UsageCounterCode.MAX_USERS, quantity);
        } else if (moduleCode.contains("STORAGE")) {
            limitService.increaseLimit(sub.getId(), UsageCounterCode.MAX_STORAGE_MB, quantity);
        } else if (moduleCode.contains("BRANCH")) {
            limitService.increaseLimit(sub.getId(), UsageCounterCode.MAX_BRANCHES, quantity);
        }
    }

    private void reverseAddonLimits(Subscription sub, String moduleCode, int quantity) {
        if (moduleCode == null) {
            return;
        }
        if (moduleCode.contains("USER")) {
            limitService.decreaseLimit(sub.getId(), UsageCounterCode.MAX_USERS, quantity);
        } else if (moduleCode.contains("STORAGE")) {
            limitService.decreaseLimit(sub.getId(), UsageCounterCode.MAX_STORAGE_MB, quantity);
        } else if (moduleCode.contains("BRANCH")) {
            limitService.decreaseLimit(sub.getId(), UsageCounterCode.MAX_BRANCHES, quantity);
        }
    }

    private SubscriptionItemType resolveItemType(String moduleCode) {
        if (moduleCode == null) {
            return SubscriptionItemType.MODULE_ADDON;
        }
        if (moduleCode.contains("USER")) {
            return SubscriptionItemType.USER_ADDON;
        }
        if (moduleCode.contains("STORAGE")) {
            return SubscriptionItemType.STORAGE_ADDON;
        }
        return SubscriptionItemType.MODULE_ADDON;
    }
}
