package com.yourcompany.erp.platform.tenants.application;

import com.yourcompany.erp.common.pagination.PageResponse;
import com.yourcompany.erp.platform.tenants.application.usecase.*;
import com.yourcompany.erp.platform.moduleaccess.domain.ModuleCode;
import com.yourcompany.erp.platform.tenants.domain.CompanySize;
import com.yourcompany.erp.platform.tenants.domain.Tenant;
import com.yourcompany.erp.platform.tenants.domain.TenantStatus;
import com.yourcompany.erp.platform.tenants.domain.TenantType;
import com.yourcompany.erp.platform.tenants.infrastructure.cache.TenantLookupCache;
import com.yourcompany.erp.platform.tenants.infrastructure.persistence.TenantPersistence;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TenantService {

    private final CreateTenantUseCase createTenantUseCase;
    private final UpdateTenantProfileUseCase updateTenantProfileUseCase;
    private final ActivateTenantUseCase activateTenantUseCase;
    private final SuspendTenantUseCase suspendTenantUseCase;
    private final ResumeTenantUseCase resumeTenantUseCase;
    private final CancelTenantUseCase cancelTenantUseCase;
    private final ArchiveTenantUseCase archiveTenantUseCase;
    private final ChangeTenantOwnerUseCase changeTenantOwnerUseCase;
    private final GetTenantHealthUseCase getTenantHealthUseCase;
    private final ListTenantsUseCase listTenantsUseCase;
    private final GetTenantModulesUseCase getTenantModulesUseCase;
    private final GetTenantUsageUseCase getTenantUsageUseCase;
    private final GetTenantAuditUseCase getTenantAuditUseCase;
    private final GetTenantSubscriptionUseCase getTenantSubscriptionUseCase;
    private final SetTenantModuleEntitlementUseCase setTenantModuleEntitlementUseCase;
    private final TenantPersistence tenantPersistence;
    private final TenantLookupCache tenantLookupCache;

    @Transactional(readOnly = true)
    public Tenant getById(UUID id) {
        return tenantLookupCache.getById(id)
                .orElseGet(() -> {
                    Tenant tenant = tenantPersistence.getById(id);
                    tenantLookupCache.put(tenant);
                    return tenant;
                });
    }

    @Transactional(readOnly = true)
    public Optional<Tenant> findBySlug(String slug) {
        return tenantLookupCache.getBySlug(slug)
                .or(() -> tenantPersistence.findBySlug(slug).map(t -> {
                    tenantLookupCache.put(t);
                    return t;
                }));
    }

    @Transactional(readOnly = true)
    public PageResponse<Tenant> search(String query, TenantStatus status, Pageable pageable) {
        return listTenantsUseCase.execute(query, status, pageable);
    }

    @Transactional
    public Tenant create(String legalName, String displayName, String slug, TenantType type,
                         String countryCode, String currency, String timezone, String locale,
                         String primaryContactEmail) {
        return createTenantUseCase.execute(legalName, displayName, slug, type,
                countryCode, currency, timezone, locale, primaryContactEmail);
    }

    @Transactional
    public Tenant create(String legalName, String displayName, String slug, TenantType type,
                         String countryCode, String currency, String timezone, String locale,
                         String primaryContactEmail, String planCode, String idempotencyKey) {
        return createTenantUseCase.execute(legalName, displayName, slug, type,
                countryCode, currency, timezone, locale, primaryContactEmail, planCode, idempotencyKey);
    }

    @Transactional
    public Tenant updateProfile(UUID id, String legalName, String displayName, String industry,
                                CompanySize companySize, String primaryContactName,
                                String primaryContactEmail, String primaryContactPhone,
                                String technicalContactName, String technicalContactEmail,
                                String technicalContactPhone) {
        return updateTenantProfileUseCase.execute(id, legalName, displayName, industry, companySize,
                primaryContactName, primaryContactEmail, primaryContactPhone,
                technicalContactName, technicalContactEmail, technicalContactPhone);
    }

    @Transactional
    public Tenant activate(UUID id) {
        return activateTenantUseCase.execute(id);
    }

    @Transactional
    public Tenant suspend(UUID id, String reason) {
        return suspendTenantUseCase.execute(id, reason);
    }

    @Transactional
    public Tenant resume(UUID id) {
        return resumeTenantUseCase.execute(id);
    }

    @Transactional
    public Tenant cancel(UUID id, String reason) {
        return cancelTenantUseCase.execute(id, reason);
    }

    @Transactional
    public Tenant archive(UUID id) {
        return archiveTenantUseCase.execute(id);
    }

    @Transactional
    public Tenant changeOwner(UUID id, UUID ownerUserId) {
        return changeTenantOwnerUseCase.execute(id, ownerUserId);
    }

    @Transactional(readOnly = true)
    public TenantHealthSnapshot getHealth(UUID id) {
        return getTenantHealthUseCase.execute(id);
    }

    @Transactional(readOnly = true)
    public TenantModulesSnapshot getModules(UUID id) {
        return getTenantModulesUseCase.execute(id);
    }

    @Transactional(readOnly = true)
    public TenantUsageSnapshot getUsage(UUID id) {
        return getTenantUsageUseCase.execute(id);
    }

    @Transactional(readOnly = true)
    public TenantSubscriptionSnapshot getSubscription(UUID id) {
        return getTenantSubscriptionUseCase.execute(id);
    }

    @Transactional(readOnly = true)
    public PageResponse<TenantAuditEntry> getAudit(UUID id, Pageable pageable) {
        return getTenantAuditUseCase.execute(id, pageable);
    }

    @Transactional
    public void enableModule(UUID tenantId, ModuleCode moduleCode, boolean enterpriseOverride, String reason) {
        setTenantModuleEntitlementUseCase.execute(tenantId, moduleCode, true, enterpriseOverride, reason);
    }

    @Transactional
    public void disableModule(UUID tenantId, ModuleCode moduleCode, String reason) {
        setTenantModuleEntitlementUseCase.execute(tenantId, moduleCode, false, true, reason);
    }
}
