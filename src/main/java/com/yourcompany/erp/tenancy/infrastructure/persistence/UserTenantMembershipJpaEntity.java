package com.yourcompany.erp.tenancy.infrastructure.persistence;

import com.yourcompany.erp.sharedkernel.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "user_tenant_memberships")
@Getter
@Setter
public class UserTenantMembershipJpaEntity extends BaseEntity {

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;

    @Column(nullable = false, length = 32)
    private String status = "ACTIVE";

    @Column(name = "is_default", nullable = false)
    private boolean isDefault;

    @Column(name = "joined_at", nullable = false)
    private Instant joinedAt = Instant.now();
}
