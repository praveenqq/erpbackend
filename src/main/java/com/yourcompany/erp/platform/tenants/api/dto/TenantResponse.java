package com.yourcompany.erp.platform.tenants.api.dto;

import com.yourcompany.erp.platform.tenants.domain.*;
import lombok.Builder;
import lombok.Getter;

import java.time.Instant;
import java.util.UUID;

@Getter
@Builder
public class TenantResponse {

    private final UUID id;
    private final String legalName;
    private final String displayName;
    private final String slug;
    private final String code;
    private final TenantStatus status;
    private final TenantType type;
    private final TenantSetupStatus setupStatus;
    private final String primaryRegion;
    private final String countryCode;
    private final String defaultCurrency;
    private final String defaultTimezone;
    private final String defaultLocale;
    private final String industry;
    private final CompanySize companySize;
    private final UUID ownerUserId;
    private final String billingCustomerId;
    private final String primaryContactName;
    private final String primaryContactEmail;
    private final String primaryContactPhone;
    private final SupportTier supportTier;
    private final String statusReason;
    private final Instant trialStartsAt;
    private final Instant trialEndsAt;
    private final Instant activatedAt;
    private final Instant suspendedAt;
    private final Instant cancelledAt;
    private final Instant archivedAt;
    private final Instant createdAt;
    private final Instant updatedAt;
    private final long version;

    public static TenantResponse from(Tenant tenant) {
        return TenantResponse.builder()
                .id(tenant.getId())
                .legalName(tenant.getLegalName())
                .displayName(tenant.getDisplayName())
                .slug(tenant.getSlug())
                .code(tenant.getCode())
                .status(tenant.getStatus())
                .type(tenant.getType())
                .setupStatus(tenant.getSetupStatus())
                .primaryRegion(tenant.getPrimaryRegion())
                .countryCode(tenant.getCountryCode())
                .defaultCurrency(tenant.getDefaultCurrency())
                .defaultTimezone(tenant.getDefaultTimezone())
                .defaultLocale(tenant.getDefaultLocale())
                .industry(tenant.getIndustry())
                .companySize(tenant.getCompanySize())
                .ownerUserId(tenant.getOwnerUserId())
                .billingCustomerId(tenant.getBillingCustomerId())
                .primaryContactName(tenant.getPrimaryContactName())
                .primaryContactEmail(tenant.getPrimaryContactEmail())
                .primaryContactPhone(tenant.getPrimaryContactPhone())
                .supportTier(tenant.getSupportTier())
                .statusReason(tenant.getStatusReason())
                .trialStartsAt(tenant.getTrialStartsAt())
                .trialEndsAt(tenant.getTrialEndsAt())
                .activatedAt(tenant.getActivatedAt())
                .suspendedAt(tenant.getSuspendedAt())
                .cancelledAt(tenant.getCancelledAt())
                .archivedAt(tenant.getArchivedAt())
                .createdAt(tenant.getCreatedAt())
                .updatedAt(tenant.getUpdatedAt())
                .version(tenant.getVersion())
                .build();
    }
}
