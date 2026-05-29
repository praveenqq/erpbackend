package com.yourcompany.erp.platform.tenants.application.usecase;

import com.yourcompany.erp.common.exception.BusinessException;
import com.yourcompany.erp.platform.provisioning.application.ProvisioningIdempotencyService;
import com.yourcompany.erp.platform.provisioning.application.TenantProvisioningService;
import com.yourcompany.erp.platform.tenants.application.policy.TenantSlugPolicy;
import com.yourcompany.erp.platform.tenants.application.policy.TenantValidationPolicy;
import com.yourcompany.erp.platform.tenants.domain.Tenant;
import com.yourcompany.erp.platform.tenants.domain.TenantType;
import com.yourcompany.erp.platform.tenants.domain.event.TenantCreatedEvent;
import com.yourcompany.erp.platform.tenants.infrastructure.cache.TenantLookupCache;
import com.yourcompany.erp.platform.tenants.infrastructure.messaging.TenantEventPublisher;
import com.yourcompany.erp.platform.tenants.infrastructure.persistence.TenantPersistence;
import com.yourcompany.erp.platform.tenants.infrastructure.persistence.TenantRepository;
import com.yourcompany.erp.security.currentuser.CurrentUserProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class CreateTenantUseCase {

    private final TenantPersistence tenantPersistence;
    private final TenantRepository tenantRepository;
    private final TenantSlugPolicy slugPolicy;
    private final TenantValidationPolicy validationPolicy;
    private final TenantEventPublisher eventPublisher;
    private final TenantProvisioningService provisioningService;
    private final ProvisioningIdempotencyService idempotencyService;
    private final TenantLookupCache tenantLookupCache;
    private final CurrentUserProvider currentUserProvider;

    @Transactional
    public Tenant execute(String legalName, String displayName, String slug, TenantType type,
                          String countryCode, String currency, String timezone, String locale,
                          String primaryContactEmail) {
        return execute(legalName, displayName, slug, type, countryCode, currency, timezone, locale,
                primaryContactEmail, null, null);
    }

    @Transactional
    public Tenant execute(String legalName, String displayName, String slug, TenantType type,
                          String countryCode, String currency, String timezone, String locale,
                          String primaryContactEmail, String planCode, String idempotencyKey) {
        String payload = legalName + "|" + slug + "|" + primaryContactEmail;
        UUID existingTenantId = idempotencyService.findExistingTenant(idempotencyKey, payload);
        if (existingTenantId != null) {
            return tenantPersistence.getById(existingTenantId);
        }
        validationPolicy.validateLegalName(legalName);
        validationPolicy.validateDisplayName(displayName);
        validationPolicy.validateEmail(primaryContactEmail);
        validationPolicy.validateCountryCode(countryCode);
        validationPolicy.validateCurrency(currency);
        validationPolicy.validateTimezone(timezone);

        String normalizedSlug = slugPolicy.normalize(slug);
        String code = slugPolicy.deriveCode(normalizedSlug);
        if (tenantPersistence.existsBySlug(normalizedSlug)) {
            throw new BusinessException("TENANT_SLUG_EXISTS", "Tenant slug already exists");
        }
        if (tenantPersistence.existsByCode(code)) {
            throw new BusinessException("TENANT_CODE_EXISTS", "Tenant code already exists");
        }
        if (primaryContactEmail != null
                && tenantRepository.existsByLegalNameIgnoreCaseAndPrimaryContactEmailIgnoreCase(
                legalName, primaryContactEmail)) {
            throw new BusinessException("TENANT_DUPLICATE_WARNING",
                    "A tenant with the same legal name and contact email may already exist");
        }

        UUID actorId = currentUserProvider.getCurrentUser().map(u -> u.userId()).orElse(null);
        Tenant tenant = Tenant.createNew(UUID.randomUUID(), legalName, displayName,
                normalizedSlug, code, type, actorId);
        if (countryCode != null) {
            tenant.changeRegion(null, countryCode);
        }
        tenant.updateDefaults(currency, timezone, locale);
        if (primaryContactEmail != null && !primaryContactEmail.isBlank()) {
            tenant.updateProfile(null, null, null, null, null,
                    primaryContactEmail.trim(), null, null, null, null);
        }
        tenant = tenantPersistence.save(tenant);
        tenantLookupCache.put(tenant);
        eventPublisher.publish(new TenantCreatedEvent(tenant.getId(), tenant.getSlug()), tenant.getId());
        provisioningService.startProvisioning(tenant, planCode);
        idempotencyService.record(idempotencyKey, tenant.getId(), payload);
        return tenantPersistence.getById(tenant.getId());
    }
}
