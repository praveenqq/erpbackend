package com.yourcompany.erp.platform.moduleaccess.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ModuleAccessDenialLogRepository extends JpaRepository<ModuleAccessDenialLogJpaEntity, UUID> {
}
