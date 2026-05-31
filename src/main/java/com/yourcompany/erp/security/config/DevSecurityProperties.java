package com.yourcompany.erp.security.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.UUID;

@Getter
@Setter
@ConfigurationProperties(prefix = "erp.dev")
public class DevSecurityProperties {

    private boolean enabled = false;
    private String authToken = "dev-token";
    private UUID userId = UUID.fromString("00000000-0000-4000-8000-000000000001");
    private UUID tenantId = UUID.fromString("00000000-0000-4000-8000-000000000002");
    private boolean bypassMembership = true;
    private boolean bypassOperationalGuard = true;
}
