package com.yourcompany.erp.platform.tenants.application.usecase;

import com.yourcompany.erp.platform.tenants.application.policy.TenantValidationPolicy;
import com.yourcompany.erp.platform.tenants.domain.CompanySize;
import com.yourcompany.erp.platform.tenants.domain.Tenant;
import com.yourcompany.erp.platform.tenants.domain.event.TenantProfileUpdatedEvent;
import com.yourcompany.erp.platform.tenants.infrastructure.cache.TenantLookupCache;
import com.yourcompany.erp.platform.tenants.infrastructure.messaging.TenantEventPublisher;
import com.yourcompany.erp.platform.tenants.infrastructure.persistence.TenantPersistence;
import com.yourcompany.erp.security.currentuser.CurrentUserProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class UpdateTenantProfileUseCase {

    private final TenantPersistence tenantPersistence;
    private final TenantValidationPolicy validationPolicy;
    private final TenantEventPublisher eventPublisher;
    private final TenantLookupCache tenantLookupCache;
    private final CurrentUserProvider currentUserProvider;

    @Transactional
    public Tenant execute(UUID tenantId, String legalName, String displayName, String industry,
                          CompanySize companySize, String primaryContactName, String primaryContactEmail,
                          String primaryContactPhone, String technicalContactName,
                          String technicalContactEmail, String technicalContactPhone) {
        validationPolicy.validateLegalName(legalName);
        validationPolicy.validateDisplayName(displayName);
        validationPolicy.validateEmail(primaryContactEmail);
        validationPolicy.validateEmail(technicalContactEmail);

        Tenant tenant = tenantPersistence.getById(tenantId);
        tenant.updateProfile(legalName, displayName, industry, companySize,
                primaryContactName, primaryContactEmail, primaryContactPhone,
                technicalContactName, technicalContactEmail, technicalContactPhone);
        currentUserProvider.getCurrentUser().ifPresent(u -> tenant.recordUpdatedBy(u.userId()));
        Tenant saved = tenantPersistence.save(tenant);
        tenantLookupCache.invalidate(saved);
        tenantLookupCache.put(saved);
        eventPublisher.publish(new TenantProfileUpdatedEvent(tenantId), tenantId);
        return saved;
    }
}
