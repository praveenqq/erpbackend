package com.yourcompany.erp.platform.tenants.infrastructure.persistence;

import com.yourcompany.erp.platform.tenants.domain.Tenant;
import org.springframework.stereotype.Component;

@Component
public class TenantMapper {

    public Tenant toDomain(TenantJpaEntity entity) {
        return Tenant.reconstitute(
                entity.getId(),
                entity.getLegalName(),
                entity.getDisplayName(),
                entity.getSlug(),
                entity.getCode(),
                entity.getStatus(),
                entity.getType(),
                entity.getPrimaryRegion(),
                entity.getCountryCode(),
                entity.getDefaultCurrency(),
                entity.getDefaultTimezone(),
                entity.getDefaultLocale(),
                entity.getIndustry(),
                entity.getCompanySize(),
                entity.getOwnerUserId(),
                entity.getBillingCustomerId(),
                entity.getPrimaryContactName(),
                entity.getPrimaryContactEmail(),
                entity.getPrimaryContactPhone(),
                entity.getTechnicalContactName(),
                entity.getTechnicalContactEmail(),
                entity.getTechnicalContactPhone(),
                entity.getSupportTier(),
                entity.getSetupStatus(),
                entity.getStatusReason(),
                entity.getTrialStartsAt(),
                entity.getTrialEndsAt(),
                entity.getActivatedAt(),
                entity.getSuspendedAt(),
                entity.getCancelledAt(),
                entity.getArchivedAt(),
                entity.getMetadata(),
                entity.getCreatedBy(),
                entity.getUpdatedBy(),
                entity.getDeletedAt(),
                entity.getVersion(),
                entity.getCreatedAt(),
                entity.getUpdatedAt());
    }

    public void applyToEntity(Tenant tenant, TenantJpaEntity entity) {
        entity.setLegalName(tenant.getLegalName());
        entity.setDisplayName(tenant.getDisplayName());
        entity.setStatus(tenant.getStatus());
        entity.setType(tenant.getType());
        entity.setPrimaryRegion(tenant.getPrimaryRegion());
        entity.setCountryCode(tenant.getCountryCode());
        entity.setDefaultCurrency(tenant.getDefaultCurrency());
        entity.setDefaultTimezone(tenant.getDefaultTimezone());
        entity.setDefaultLocale(tenant.getDefaultLocale());
        entity.setIndustry(tenant.getIndustry());
        entity.setCompanySize(tenant.getCompanySize());
        entity.setOwnerUserId(tenant.getOwnerUserId());
        entity.setBillingCustomerId(tenant.getBillingCustomerId());
        entity.setPrimaryContactName(tenant.getPrimaryContactName());
        entity.setPrimaryContactEmail(tenant.getPrimaryContactEmail());
        entity.setPrimaryContactPhone(tenant.getPrimaryContactPhone());
        entity.setTechnicalContactName(tenant.getTechnicalContactName());
        entity.setTechnicalContactEmail(tenant.getTechnicalContactEmail());
        entity.setTechnicalContactPhone(tenant.getTechnicalContactPhone());
        entity.setSupportTier(tenant.getSupportTier());
        entity.setSetupStatus(tenant.getSetupStatus());
        entity.setStatusReason(tenant.getStatusReason());
        entity.setTrialStartsAt(tenant.getTrialStartsAt());
        entity.setTrialEndsAt(tenant.getTrialEndsAt());
        entity.setActivatedAt(tenant.getActivatedAt());
        entity.setSuspendedAt(tenant.getSuspendedAt());
        entity.setCancelledAt(tenant.getCancelledAt());
        entity.setArchivedAt(tenant.getArchivedAt());
        entity.setMetadata(tenant.getMetadataJson());
        entity.setCreatedBy(tenant.getCreatedBy());
        entity.setUpdatedBy(tenant.getUpdatedBy());
        entity.setDeletedAt(tenant.getDeletedAt());
    }

    public TenantJpaEntity toNewEntity(Tenant tenant) {
        TenantJpaEntity entity = new TenantJpaEntity();
        entity.setId(tenant.getId());
        entity.setSlug(tenant.getSlug());
        entity.setCode(tenant.getCode());
        applyToEntity(tenant, entity);
        return entity;
    }
}
