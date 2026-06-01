package com.yourcompany.erp.platform.moduleaccess.api;

import com.yourcompany.erp.common.response.ApiResponse;
import com.yourcompany.erp.platform.moduleaccess.api.dto.MeProfileResponse;
import com.yourcompany.erp.platform.moduleaccess.application.MeSessionService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Session bootstrap without requiring tenant context in the request (home tenant from ERP user record).
 */
@RestController
@RequestMapping("/v1/me")
@RequiredArgsConstructor
public class MeSessionController {

    private final MeSessionService meSessionService;

    @GetMapping("/session")
    public ApiResponse<MeProfileResponse> session() {
        return ApiResponse.ok(meSessionService.buildSession());
    }
}
