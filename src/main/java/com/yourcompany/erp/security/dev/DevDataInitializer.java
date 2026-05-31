package com.yourcompany.erp.security.dev;

import com.yourcompany.erp.security.config.DevSecurityProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
@ConditionalOnProperty(name = "erp.dev.enabled", havingValue = "true")
public class DevDataInitializer implements ApplicationRunner {

    private final DevSecurityProperties devSecurityProperties;
    private final JdbcTemplate jdbcTemplate;

    @Override
    public void run(ApplicationArguments args) {
        int inserted = jdbcTemplate.update("""
                INSERT INTO tenants (
                    id, legal_name, display_name, slug, code, status, type, setup_status,
                    country_code, default_currency, default_timezone, default_locale,
                    primary_contact_email, metadata, created_at, updated_at, version
                ) VALUES (
                    ?, 'Dev Tenant Ltd', 'Dev Tenant', 'dev-tenant', 'DEV001',
                    'ACTIVE', 'STANDARD', 'COMPLETED',
                    'US', 'USD', 'UTC', 'en-US',
                    'dev@localhost', '{}'::jsonb, now(), now(), 0
                ) ON CONFLICT (id) DO NOTHING
                """, devSecurityProperties.getTenantId());
        if (inserted > 0) {
            log.info("Seeded dev tenant {}", devSecurityProperties.getTenantId());
        }
    }
}
