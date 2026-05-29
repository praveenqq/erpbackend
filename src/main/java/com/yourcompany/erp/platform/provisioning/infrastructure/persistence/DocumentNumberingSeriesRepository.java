package com.yourcompany.erp.platform.provisioning.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface DocumentNumberingSeriesRepository extends JpaRepository<DocumentNumberingSeriesJpaEntity, UUID> {

    Optional<DocumentNumberingSeriesJpaEntity> findByTenantIdAndDocumentType(UUID tenantId, String documentType);
}
