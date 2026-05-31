package com.yourcompany.erp.security.config;

import com.yourcompany.erp.security.dev.DevAuthenticationFilter;
import com.yourcompany.erp.security.jwt.JwtAuthenticationFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.ObjectProvider;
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
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final ObjectProvider<DevAuthenticationFilter> devAuthenticationFilter;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .cors(Customizer.withDefaults())
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/actuator/health", "/actuator/info").permitAll()
                        .requestMatchers(HttpMethod.POST, "/v1/auth/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/v1/webhooks/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/v1/public/plans/**").permitAll()
                        .requestMatchers("/v1/superadmin/**", "/v1/super-admin/**")
                                .hasAnyAuthority("SUPER_ADMIN_ACCESS", "SUPER_ADMIN_TENANT_READ",
                                        "SUPER_ADMIN_TENANT_WRITE", "SUPER_ADMIN_SUBSCRIPTION_MANAGE",
                                        "SUPER_ADMIN_MODULE_MANAGE", "SUPER_ADMIN_IMPERSONATE",
                                        "SUPER_ADMIN_BILLING_MANAGE", "SUPER_ADMIN_AUDIT_READ",
                                        "SUPER_ADMIN_DANGEROUS_ACTION", "SUPER_ADMIN_PROVISIONING_MANAGE",
                                        "PLAN_CREATE", "PLAN_UPDATE", "PLAN_PUBLISH", "PLAN_DEPRECATE",
                                        "PLAN_VIEW_INTERNAL", "PLAN_PRICE_MANAGE", "PLAN_LIMIT_MANAGE",
                                        "PLAN_ENTITLEMENT_MANAGE")
                        .anyRequest().authenticated());
        http.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
        devAuthenticationFilter.ifAvailable(filter ->
                http.addFilterBefore(filter, jwtAuthenticationFilter.getClass()));
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
