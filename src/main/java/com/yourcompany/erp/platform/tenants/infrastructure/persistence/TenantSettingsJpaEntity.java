package com.yourcompany.erp.platform.tenants.infrastructure.persistence;

import com.yourcompany.erp.sharedkernel.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Entity
@Table(name = "tenant_settings")
@Getter
@Setter
public class TenantSettingsJpaEntity extends BaseEntity {

    @Column(name = "tenant_id", nullable = false, unique = true)
    private UUID tenantId;

    @Column(nullable = false, length = 64)
    private String timezone = "UTC";

    @Column(nullable = false, length = 16)
    private String locale = "en-US";

    @Column(nullable = false, length = 8)
    private String currency = "USD";

    @Column(name = "date_format", nullable = false, length = 32)
    private String dateFormat = "yyyy-MM-dd";

    @Column(name = "fiscal_year_start_month", nullable = false)
    private int fiscalYearStartMonth = 1;

    @Column(name = "week_start_day", nullable = false)
    private int weekStartDay = 1;

    @Column(name = "working_days_default", nullable = false, length = 32)
    private String workingDaysDefault = "MON-FRI";

    @Column(name = "password_policy", columnDefinition = "jsonb")
    private String passwordPolicy = "{}";

    @Column(name = "session_policy", columnDefinition = "jsonb")
    private String sessionPolicy = "{}";

    @Column(name = "allowed_domains", columnDefinition = "jsonb")
    private String allowedDomains = "[]";

    @Column(name = "file_storage_quota_mb", nullable = false)
    private long fileStorageQuotaMb = 1024;

    @Column(name = "user_limit", nullable = false)
    private int userLimit = 50;

    @Column(name = "branch_limit", nullable = false)
    private int branchLimit = 5;

    @Column(name = "company_limit", nullable = false)
    private int companyLimit = 1;

    @Column(name = "mfa_required", nullable = false)
    private boolean mfaRequired;

    @Column(name = "sso_config", columnDefinition = "jsonb")
    private String ssoConfig = "{}";
}
