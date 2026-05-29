package com.yourcompany.erp.platform.subscriptions.application.usecase;

import com.yourcompany.erp.platform.moduleaccess.internal.ModuleAccessInternalApi;
import com.yourcompany.erp.platform.subscriptions.infrastructure.persistence.SubscriptionPersistence;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class GetSubscriptionEntitlementsUseCase {

    private final SubscriptionPersistence subscriptionPersistence;
    private final ModuleAccessInternalApi moduleAccessInternalApi;

    @Transactional(readOnly = true)
    public List<ModuleAccessInternalApi.ModuleEntitlementSnapshot> execute(UUID subscriptionId) {
        var sub = subscriptionPersistence.getById(subscriptionId);
        return moduleAccessInternalApi.listEntitlementSnapshots(sub.getTenantId());
    }
}
