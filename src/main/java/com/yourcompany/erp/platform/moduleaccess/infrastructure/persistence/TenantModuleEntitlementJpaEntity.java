package com.yourcompany.erp.platform.moduleaccess.infrastructure.persistence;

import com.yourcompany.erp.platform.moduleaccess.domain.AccessMode;
import com.yourcompany.erp.platform.moduleaccess.domain.EntitlementSource;
import com.yourcompany.erp.platform.moduleaccess.domain.ModuleAccessStatus;
import com.yourcompany.erp.platform.moduleaccess.domain.ModuleCode;
import com.yourcompany.erp.sharedkernel.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "tenant_module_entitlements")
@Getter
@Setter
public class TenantModuleEntitlementJpaEntity extends BaseEntity {

    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;

    @Column(name = "company_id")
    private UUID companyId;

    @Enumerated(EnumType.STRING)
    @Column(name = "module_code", nullable = false)
    private ModuleCode moduleCode;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ModuleAccessStatus status;

    @Enumerated(EnumType.STRING)
    @Column(name = "access_mode", nullable = false)
    private AccessMode accessMode = AccessMode.FULL_ACCESS;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EntitlementSource source = EntitlementSource.PLAN;

    @Column(name = "starts_at")
    private Instant startsAt;

    @Column(name = "ends_at")
    private Instant endsAt;

    @Column(name = "grace_until")
    private Instant graceUntil;

    @Column(name = "enabled_by")
    private UUID enabledBy;

    @Column(name = "disabled_by")
    private UUID disabledBy;

    private String reason;

    @Column(name = "metadata", columnDefinition = "jsonb")
    private String metadataJson = "{}";

    @Version
    @Column(name = "entitlement_version")
    private long entitlementVersion;

    @Column(name = "last_used_at")
    private Instant lastUsedAt;
}
