package com.yourcompany.erp.security.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;

@Configuration
@ConditionalOnProperty(name = "erp.security.keycloak.enabled", havingValue = "true")
@EnableConfigurationProperties(KeycloakSecurityProperties.class)
public class KeycloakResourceServerConfig {

    @Bean
    public JwtDecoder jwtDecoder(KeycloakSecurityProperties properties) {
        return NimbusJwtDecoder.withIssuerLocation(properties.getIssuerUri()).build();
    }
}
