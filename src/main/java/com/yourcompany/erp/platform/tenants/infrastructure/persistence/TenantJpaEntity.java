package com.yourcompany.erp.platform.tenants.infrastructure.persistence;

import com.yourcompany.erp.platform.tenants.domain.CompanySize;
import com.yourcompany.erp.platform.tenants.domain.SupportTier;
import com.yourcompany.erp.platform.tenants.domain.TenantSetupStatus;
import com.yourcompany.erp.platform.tenants.domain.TenantStatus;
import com.yourcompany.erp.platform.tenants.domain.TenantType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.SQLRestriction;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "tenants")
@Getter
@Setter
@SQLRestriction("deleted_at IS NULL")
public class TenantJpaEntity {

    @Id
    @Column(nullable = false, updatable = false)
    private UUID id;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Instant.now();

    @Column(name = "legal_name", nullable = false)
    private String legalName;

    @Column(name = "display_name", nullable = false)
    private String displayName;

    @Column(nullable = false, unique = true, length = 100)
    private String slug;

    @Column(nullable = false, unique = true, length = 64)
    private String code;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private TenantStatus status;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private TenantType type;

    @Column(name = "primary_region", length = 64)
    private String primaryRegion;

    @Column(name = "country_code", length = 8)
    private String countryCode;

    @Column(name = "default_currency", nullable = false, length = 8)
    private String defaultCurrency = "USD";

    @Column(name = "default_timezone", nullable = false, length = 64)
    private String defaultTimezone = "UTC";

    @Column(name = "default_locale", nullable = false, length = 16)
    private String defaultLocale = "en-US";

    private String industry;

    @Enumerated(EnumType.STRING)
    @Column(name = "company_size", length = 32)
    private CompanySize companySize;

    @Column(name = "owner_user_id")
    private UUID ownerUserId;

    @Column(name = "billing_customer_id", length = 128)
    private String billingCustomerId;

    @Column(name = "primary_contact_name")
    private String primaryContactName;

    @Column(name = "primary_contact_email")
    private String primaryContactEmail;

    @Column(name = "primary_contact_phone", length = 64)
    private String primaryContactPhone;

    @Column(name = "technical_contact_name")
    private String technicalContactName;

    @Column(name = "technical_contact_email")
    private String technicalContactEmail;

    @Column(name = "technical_contact_phone", length = 64)
    private String technicalContactPhone;

    @Enumerated(EnumType.STRING)
    @Column(name = "support_tier", nullable = false, length = 32)
    private SupportTier supportTier = SupportTier.STANDARD;

    @Enumerated(EnumType.STRING)
    @Column(name = "setup_status", nullable = false, length = 32)
    private TenantSetupStatus setupStatus = TenantSetupStatus.NOT_STARTED;

    @Column(name = "status_reason", columnDefinition = "TEXT")
    private String statusReason;

    @Column(name = "trial_starts_at")
    private Instant trialStartsAt;

    @Column(name = "trial_ends_at")
    private Instant trialEndsAt;

    @Column(name = "activated_at")
    private Instant activatedAt;

    @Column(name = "suspended_at")
    private Instant suspendedAt;

    @Column(name = "cancelled_at")
    private Instant cancelledAt;

    @Column(name = "archived_at")
    private Instant archivedAt;

    @Column(columnDefinition = "jsonb")
    private String metadata = "{}";

    @Column(name = "created_by")
    private UUID createdBy;

    @Column(name = "updated_by")
    private UUID updatedBy;

    @Column(name = "deleted_at")
    private Instant deletedAt;

    @Version
    @Column(nullable = false)
    private long version;
}
