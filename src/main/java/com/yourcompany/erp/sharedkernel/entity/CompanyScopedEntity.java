package com.yourcompany.erp.sharedkernel.entity;

import jakarta.persistence.MappedSuperclass;

/**
 * Marker for entities that must always belong to a company within a tenant.
 * {@code companyId} on {@link TenantScopedEntity} must be set before persist.
 */
@MappedSuperclass
public abstract class CompanyScopedEntity extends TenantScopedEntity {
}
