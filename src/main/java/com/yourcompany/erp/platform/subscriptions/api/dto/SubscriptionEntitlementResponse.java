package com.yourcompany.erp.platform.subscriptions.api.dto;

import com.yourcompany.erp.platform.moduleaccess.internal.ModuleAccessInternalApi;
import lombok.Builder;
import lombok.Value;

import java.util.UUID;

@Value
@Builder
public class SubscriptionEntitlementResponse {

    UUID tenantId;
    String moduleCode;
    String status;

    public static SubscriptionEntitlementResponse from(ModuleAccessInternalApi.ModuleEntitlementSnapshot entity) {
        return SubscriptionEntitlementResponse.builder()
                .tenantId(entity.tenantId())
                .moduleCode(entity.moduleCode().name())
                .status(entity.status().name())
                .build();
    }
}
