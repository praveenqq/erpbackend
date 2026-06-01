package com.yourcompany.erp.identity.infrastructure.persistence;

import com.yourcompany.erp.sharedkernel.entity.AuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.SQLRestriction;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "users")
@Getter
@Setter
@SQLRestriction("deleted_at IS NULL")
public class UserJpaEntity extends AuditableEntity {

    @Column(name = "tenant_id", nullable = false, updatable = false)
    private UUID tenantId;

    @Column(nullable = false)
    private String email;

    @Column(name = "keycloak_subject", unique = true)
    private String keycloakSubject;

    @Column(name = "password_hash")
    private String passwordHash;

    @Column(name = "first_name", length = 128)
    private String firstName;

    @Column(name = "last_name", length = 128)
    private String lastName;

    @Column(nullable = false, length = 50)
    private String status = "ACTIVE";

    @Column(name = "deleted_at")
    private Instant deletedAt;
}
