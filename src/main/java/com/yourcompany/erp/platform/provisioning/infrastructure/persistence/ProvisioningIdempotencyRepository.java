package com.yourcompany.erp.platform.provisioning.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface ProvisioningIdempotencyRepository extends JpaRepository<ProvisioningIdempotencyJpaEntity, UUID> {

    Optional<ProvisioningIdempotencyJpaEntity> findByIdempotencyKey(String idempotencyKey);
}
