package com.yourcompany.erp.platform.subscriptions.api.dto;

import com.yourcompany.erp.platform.subscriptions.infrastructure.persistence.SubscriptionAddonJpaEntity;
import lombok.Builder;
import lombok.Value;

import java.util.UUID;

@Value
@Builder
public class SubscriptionAddonResponse {

    UUID id;
    String addonCode;
    String name;
    String moduleCode;
    int quantity;
    String status;

    public static SubscriptionAddonResponse from(SubscriptionAddonJpaEntity entity) {
        return SubscriptionAddonResponse.builder()
                .id(entity.getId())
                .addonCode(entity.getAddonCode())
                .name(entity.getName())
                .moduleCode(entity.getModuleCode())
                .quantity(entity.getQuantity())
                .status(entity.getStatus())
                .build();
    }
}
