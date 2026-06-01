package com.yourcompany.erp.platform.moduleaccess.api.dto;

import lombok.Builder;
import lombok.Value;

/**
 * Matches frontend OpenAPI contract ({@code code}, {@code path}, {@code enabled}).
 */
@Value
@Builder
public class NavigationItemResponse {
    String code;
    String label;
    String path;
    String icon;
    boolean enabled;
    String blockedReason;
    String reasonMessage;
    String entitlementStatus;
}
