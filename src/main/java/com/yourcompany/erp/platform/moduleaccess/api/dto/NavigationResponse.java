package com.yourcompany.erp.platform.moduleaccess.api.dto;

import lombok.Builder;
import lombok.Value;

import java.util.List;

@Value
@Builder
public class NavigationResponse {
    List<NavigationItemResponse> items;
    int setupProgressPercent;
    boolean minimumSetupComplete;
}
