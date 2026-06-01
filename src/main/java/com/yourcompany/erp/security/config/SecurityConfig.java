package com.yourcompany.erp.security.config;

import com.yourcompany.erp.security.dev.DevAuthenticationFilter;
import com.yourcompany.erp.security.jwt.JwtAuthenticationFilter;
import com.yourcompany.erp.security.keycloak.KeycloakPermissionEnrichmentFilter;
import com.yourcompany.erp.security.keycloak.KeycloakPermissionEnrichmentService;
import com.yourcompany.erp.tenancy.filter.TenantContextFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.web.access.intercept.AuthorizationFilter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final ObjectProvider<JwtAuthenticationFilter> jwtAuthenticationFilter;
    private final ObjectProvider<DevAuthenticationFilter> devAuthenticationFilter;
    private final ObjectProvider<TenantContextFilter> tenantContextFilter;

    @Bean
    @ConditionalOnProperty(name = "erp.security.keycloak.enabled", havingValue = "false", matchIfMissing = true)
    public SecurityFilterChain legacyJwtSecurityFilterChain(HttpSecurity http) throws Exception {
        configureCommon(http);
        jwtAuthenticationFilter.ifAvailable(filter -> {
            http.addFilterBefore(filter, UsernamePasswordAuthenticationFilter.class);
            tenantContextFilter.ifAvailable(tenantFilter ->
                    http.addFilterAfter(tenantFilter, JwtAuthenticationFilter.class));
        });
        devAuthenticationFilter.ifAvailable(filter ->
                http.addFilterBefore(filter, JwtAuthenticationFilter.class));
        return http.build();
    }

    @Bean
    @ConditionalOnProperty(name = "erp.security.keycloak.enabled", havingValue = "true")
    public SecurityFilterChain keycloakSecurityFilterChain(
            HttpSecurity http,
            JwtDecoder jwtDecoder,
            KeycloakPermissionEnrichmentFilter keycloakPermissionEnrichmentFilter) throws Exception {
        configureCommon(http);
        http.oauth2ResourceServer(oauth2 -> oauth2.jwt(jwt -> jwt.decoder(jwtDecoder)));
        http.addFilterBefore(keycloakPermissionEnrichmentFilter, AuthorizationFilter.class);
        tenantContextFilter.ifAvailable(filter ->
                http.addFilterAfter(filter, KeycloakPermissionEnrichmentFilter.class));
        return http.build();
    }

    @Bean
    @ConditionalOnProperty(name = "erp.security.keycloak.enabled", havingValue = "true")
    public KeycloakPermissionEnrichmentFilter keycloakPermissionEnrichmentFilter(
            KeycloakPermissionEnrichmentService enrichmentService) {
        return new KeycloakPermissionEnrichmentFilter(enrichmentService);
    }

    private void configureCommon(HttpSecurity http) throws Exception {
        http
                .cors(Customizer.withDefaults())
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/actuator/health", "/actuator/info").permitAll()
                        .requestMatchers(HttpMethod.POST, "/v1/auth/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/v1/webhooks/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/v1/public/plans/**").permitAll()
                        .requestMatchers("/v1/superadmin/**", "/v1/super-admin/**").authenticated()
                        .anyRequest().authenticated());
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
