package com.yourcompany.erp.platform.tenants.application;

import com.yourcompany.erp.platform.tenants.infrastructure.persistence.TenantSettingsJpaEntity;
import com.yourcompany.erp.platform.tenants.infrastructure.persistence.TenantSettingsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TenantSettingsService {

    private final TenantSettingsRepository tenantSettingsRepository;

    @Transactional
    public TenantSettingsJpaEntity seedDefaults(UUID tenantId, String timezone, String locale, String currency) {
        return tenantSettingsRepository.findByTenantId(tenantId).orElseGet(() -> {
            TenantSettingsJpaEntity settings = new TenantSettingsJpaEntity();
            settings.setTenantId(tenantId);
            settings.setTimezone(timezone != null ? timezone : "UTC");
            settings.setLocale(locale != null ? locale : "en-US");
            settings.setCurrency(currency != null ? currency : "USD");
            return tenantSettingsRepository.save(settings);
        });
    }

    @Transactional(readOnly = true)
    public TenantSettingsJpaEntity getByTenantId(UUID tenantId) {
        return tenantSettingsRepository.findByTenantId(tenantId).orElse(null);
    }
}
