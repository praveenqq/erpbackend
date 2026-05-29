package com.yourcompany.erp.platform.tenants.domain;

import com.yourcompany.erp.common.exception.DomainException;

import java.time.Instant;
import java.util.UUID;

/**
 * Tenant aggregate root — lifecycle transitions only through domain methods.
 */
public class Tenant {

    private final UUID id;
    private String legalName;
    private String displayName;
    private final String slug;
    private final String code;
    private TenantStatus status;
    private TenantType type;
    private String primaryRegion;
    private String countryCode;
    private String defaultCurrency;
    private String defaultTimezone;
    private String defaultLocale;
    private String industry;
    private CompanySize companySize;
    private UUID ownerUserId;
    private String billingCustomerId;
    private String primaryContactName;
    private String primaryContactEmail;
    private String primaryContactPhone;
    private String technicalContactName;
    private String technicalContactEmail;
    private String technicalContactPhone;
    private SupportTier supportTier;
    private TenantSetupStatus setupStatus;
    private String statusReason;
    private Instant trialStartsAt;
    private Instant trialEndsAt;
    private Instant activatedAt;
    private Instant suspendedAt;
    private Instant cancelledAt;
    private Instant archivedAt;
    private String metadataJson;
    private UUID createdBy;
    private UUID updatedBy;
    private Instant deletedAt;
    private long version;
    private Instant createdAt;
    private Instant updatedAt;

    private Tenant(UUID id, String legalName, String displayName, String slug, String code,
                     TenantStatus status, TenantType type) {
        this.id = id;
        this.legalName = legalName;
        this.displayName = displayName;
        this.slug = slug;
        this.code = code;
        this.status = status;
        this.type = type;
        this.defaultCurrency = "USD";
        this.defaultTimezone = "UTC";
        this.defaultLocale = "en-US";
        this.supportTier = SupportTier.STANDARD;
        this.setupStatus = TenantSetupStatus.NOT_STARTED;
        this.metadataJson = "{}";
        this.createdAt = Instant.now();
        this.updatedAt = this.createdAt;
    }

    public static Tenant createNew(UUID id, String legalName, String displayName, String slug,
                                   String code, TenantType type, UUID createdBy) {
        Tenant tenant = new Tenant(id, legalName, displayName, slug, code, TenantStatus.PENDING, type);
        tenant.createdBy = createdBy;
        tenant.updatedBy = createdBy;
        if (type == TenantType.TRIAL) {
            tenant.trialStartsAt = Instant.now();
            tenant.trialEndsAt = tenant.trialStartsAt.plusSeconds(14L * 24 * 3600);
        }
        return tenant;
    }

    public static Tenant reconstitute(UUID id, String legalName, String displayName, String slug,
                                      String code, TenantStatus status, TenantType type,
                                      String primaryRegion, String countryCode,
                                      String defaultCurrency, String defaultTimezone, String defaultLocale,
                                      String industry, CompanySize companySize,
                                      UUID ownerUserId, String billingCustomerId,
                                      String primaryContactName, String primaryContactEmail,
                                      String primaryContactPhone,
                                      String technicalContactName, String technicalContactEmail,
                                      String technicalContactPhone,
                                      SupportTier supportTier, TenantSetupStatus setupStatus,
                                      String statusReason,
                                      Instant trialStartsAt, Instant trialEndsAt,
                                      Instant activatedAt, Instant suspendedAt,
                                      Instant cancelledAt, Instant archivedAt,
                                      String metadataJson, UUID createdBy, UUID updatedBy,
                                      Instant deletedAt, long version,
                                      Instant createdAt, Instant updatedAt) {
        Tenant tenant = new Tenant(id, legalName, displayName, slug, code, status, type);
        tenant.primaryRegion = primaryRegion;
        tenant.countryCode = countryCode;
        tenant.defaultCurrency = defaultCurrency;
        tenant.defaultTimezone = defaultTimezone;
        tenant.defaultLocale = defaultLocale;
        tenant.industry = industry;
        tenant.companySize = companySize;
        tenant.ownerUserId = ownerUserId;
        tenant.billingCustomerId = billingCustomerId;
        tenant.primaryContactName = primaryContactName;
        tenant.primaryContactEmail = primaryContactEmail;
        tenant.primaryContactPhone = primaryContactPhone;
        tenant.technicalContactName = technicalContactName;
        tenant.technicalContactEmail = technicalContactEmail;
        tenant.technicalContactPhone = technicalContactPhone;
        tenant.supportTier = supportTier != null ? supportTier : SupportTier.STANDARD;
        tenant.setupStatus = setupStatus != null ? setupStatus : TenantSetupStatus.NOT_STARTED;
        tenant.statusReason = statusReason;
        tenant.trialStartsAt = trialStartsAt;
        tenant.trialEndsAt = trialEndsAt;
        tenant.activatedAt = activatedAt;
        tenant.suspendedAt = suspendedAt;
        tenant.cancelledAt = cancelledAt;
        tenant.archivedAt = archivedAt;
        tenant.metadataJson = metadataJson != null ? metadataJson : "{}";
        tenant.createdBy = createdBy;
        tenant.updatedBy = updatedBy;
        tenant.deletedAt = deletedAt;
        tenant.version = version;
        tenant.createdAt = createdAt;
        tenant.updatedAt = updatedAt;
        return tenant;
    }

    public void startProvisioning() {
        assertNotDeleted();
        assertStatus(TenantStatus.PENDING, "Only pending tenants can start provisioning");
        this.status = TenantStatus.PROVISIONING;
        this.setupStatus = TenantSetupStatus.IN_PROGRESS;
        touch();
    }

    public void markProvisioningFailed(String reason) {
        assertNotDeleted();
        this.setupStatus = TenantSetupStatus.FAILED;
        this.statusReason = reason;
        touch();
    }

    public void markProvisioned() {
        assertNotDeleted();
        assertStatus(TenantStatus.PROVISIONING, "Only provisioning tenants can be marked provisioned");
        this.setupStatus = TenantSetupStatus.COMPLETED;
        touch();
    }

    public void activate() {
        assertNotDeleted();
        if (status == TenantStatus.ARCHIVED || status == TenantStatus.CANCELLED) {
            throw DomainException.of("Cannot activate tenant in status " + status);
        }
        if (status == TenantStatus.PENDING) {
            throw DomainException.of("Tenant must complete provisioning before activation");
        }
        if (status != TenantStatus.PROVISIONING && status != TenantStatus.SUSPENDED) {
            throw DomainException.of("Cannot activate tenant from status " + status);
        }
        if (status == TenantStatus.PROVISIONING && setupStatus != TenantSetupStatus.COMPLETED) {
            throw DomainException.of("Provisioning must complete before activation");
        }
        this.status = TenantStatus.ACTIVE;
        this.activatedAt = Instant.now();
        this.statusReason = null;
        this.suspendedAt = null;
        touch();
    }

    public void suspend(String reason) {
        assertNotDeleted();
        assertStatus(TenantStatus.ACTIVE, "Only active tenants can be suspended");
        if (reason == null || reason.isBlank()) {
            throw DomainException.of("Suspension reason is required");
        }
        this.status = TenantStatus.SUSPENDED;
        this.statusReason = reason.trim();
        this.suspendedAt = Instant.now();
        touch();
    }

    public void resume() {
        assertNotDeleted();
        assertStatus(TenantStatus.SUSPENDED, "Only suspended tenants can be resumed");
        this.status = TenantStatus.ACTIVE;
        this.statusReason = null;
        this.suspendedAt = null;
        touch();
    }

    public void cancel(String reason) {
        assertNotDeleted();
        if (status != TenantStatus.ACTIVE && status != TenantStatus.SUSPENDED) {
            throw DomainException.of("Only active or suspended tenants can be cancelled");
        }
        if (reason == null || reason.isBlank()) {
            throw DomainException.of("Cancellation reason is required");
        }
        this.status = TenantStatus.CANCELLED;
        this.statusReason = reason.trim();
        this.cancelledAt = Instant.now();
        touch();
    }

    public void archive() {
        assertNotDeleted();
        assertStatus(TenantStatus.CANCELLED, "Only cancelled tenants can be archived");
        this.status = TenantStatus.ARCHIVED;
        this.archivedAt = Instant.now();
        touch();
    }

    public void changeOwner(UUID userId) {
        assertNotDeleted();
        if (userId == null) {
            throw DomainException.of("Owner user id is required");
        }
        this.ownerUserId = userId;
        touch();
    }

    public void assignBillingCustomer(String billingCustomerId) {
        assertNotDeleted();
        this.billingCustomerId = billingCustomerId;
        touch();
    }

    public void updateProfile(String legalName, String displayName, String industry,
                              CompanySize companySize, String primaryContactName,
                              String primaryContactEmail, String primaryContactPhone,
                              String technicalContactName, String technicalContactEmail,
                              String technicalContactPhone) {
        assertNotDeleted();
        if (status == TenantStatus.ARCHIVED) {
            throw DomainException.of("Archived tenants are read-only");
        }
        if (legalName != null && !legalName.isBlank()) {
            this.legalName = legalName.trim();
        }
        if (displayName != null && !displayName.isBlank()) {
            this.displayName = displayName.trim();
        }
        this.industry = industry;
        this.companySize = companySize;
        this.primaryContactName = primaryContactName;
        this.primaryContactEmail = primaryContactEmail;
        this.primaryContactPhone = primaryContactPhone;
        this.technicalContactName = technicalContactName;
        this.technicalContactEmail = technicalContactEmail;
        this.technicalContactPhone = technicalContactPhone;
        touch();
    }

    public void changeRegion(String primaryRegion, String countryCode) {
        assertNotDeleted();
        if (status == TenantStatus.ARCHIVED) {
            throw DomainException.of("Archived tenants are read-only");
        }
        this.primaryRegion = primaryRegion;
        this.countryCode = countryCode;
        touch();
    }

    public void updateDefaults(String currency, String timezone, String locale) {
        assertNotDeleted();
        if (status == TenantStatus.ARCHIVED) {
            throw DomainException.of("Archived tenants are read-only");
        }
        if (currency != null) {
            this.defaultCurrency = currency;
        }
        if (timezone != null) {
            this.defaultTimezone = timezone;
        }
        if (locale != null) {
            this.defaultLocale = locale;
        }
        touch();
    }

    public void softDelete() {
        if (deletedAt != null) {
            return;
        }
        this.deletedAt = Instant.now();
        touch();
    }

    public void recordUpdatedBy(UUID userId) {
        this.updatedBy = userId;
        touch();
    }

    public boolean isOperational() {
        return status == TenantStatus.ACTIVE && deletedAt == null;
    }

    public boolean isReadOnly() {
        return status == TenantStatus.ARCHIVED;
    }

    private void assertStatus(TenantStatus expected, String message) {
        if (status != expected) {
            throw DomainException.of(message);
        }
    }

    private void assertNotDeleted() {
        if (deletedAt != null) {
            throw DomainException.of("Tenant has been deleted");
        }
    }

    private void touch() {
        this.updatedAt = Instant.now();
    }

    public UUID getId() { return id; }
    public String getLegalName() { return legalName; }
    public String getDisplayName() { return displayName; }
    public String getSlug() { return slug; }
    public String getCode() { return code; }
    public TenantStatus getStatus() { return status; }
    public TenantType getType() { return type; }
    public String getPrimaryRegion() { return primaryRegion; }
    public String getCountryCode() { return countryCode; }
    public String getDefaultCurrency() { return defaultCurrency; }
    public String getDefaultTimezone() { return defaultTimezone; }
    public String getDefaultLocale() { return defaultLocale; }
    public String getIndustry() { return industry; }
    public CompanySize getCompanySize() { return companySize; }
    public UUID getOwnerUserId() { return ownerUserId; }
    public String getBillingCustomerId() { return billingCustomerId; }
    public String getPrimaryContactName() { return primaryContactName; }
    public String getPrimaryContactEmail() { return primaryContactEmail; }
    public String getPrimaryContactPhone() { return primaryContactPhone; }
    public String getTechnicalContactName() { return technicalContactName; }
    public String getTechnicalContactEmail() { return technicalContactEmail; }
    public String getTechnicalContactPhone() { return technicalContactPhone; }
    public SupportTier getSupportTier() { return supportTier; }
    public TenantSetupStatus getSetupStatus() { return setupStatus; }
    public String getStatusReason() { return statusReason; }
    public Instant getTrialStartsAt() { return trialStartsAt; }
    public Instant getTrialEndsAt() { return trialEndsAt; }
    public Instant getActivatedAt() { return activatedAt; }
    public Instant getSuspendedAt() { return suspendedAt; }
    public Instant getCancelledAt() { return cancelledAt; }
    public Instant getArchivedAt() { return archivedAt; }
    public String getMetadataJson() { return metadataJson; }
    public UUID getCreatedBy() { return createdBy; }
    public UUID getUpdatedBy() { return updatedBy; }
    public Instant getDeletedAt() { return deletedAt; }
    public long getVersion() { return version; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }

    /** @deprecated use {@link #getDisplayName()} */
    public String getName() { return displayName; }
}
