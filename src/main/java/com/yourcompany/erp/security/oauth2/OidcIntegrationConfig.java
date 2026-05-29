package com.yourcompany.erp.security.oauth2;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;

/**
 * Enable Keycloak/OIDC client by adding spring-boot-starter-oauth2-client
 * and setting erp.oauth2.enabled=true.
 */
@Configuration
@ConditionalOnProperty(name = "erp.oauth2.enabled", havingValue = "true")
public class OidcIntegrationConfig {
}
