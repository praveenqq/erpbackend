package com.yourcompany.erp.security.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
@EnableConfigurationProperties({DevSecurityProperties.class, KeycloakSecurityProperties.class})
public class DevSecurityConfiguration {
}
