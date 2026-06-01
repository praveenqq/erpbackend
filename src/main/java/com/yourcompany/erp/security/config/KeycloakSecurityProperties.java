package com.yourcompany.erp.security.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "erp.security.keycloak")
public class KeycloakSecurityProperties {

    /**
     * When true, API accepts Keycloak-issued JWTs (OAuth2 resource server) and resolves ERP permissions from the database.
     */
    private boolean enabled = false;

    private String issuerUri = "http://localhost:8180/realms/erp";
}
