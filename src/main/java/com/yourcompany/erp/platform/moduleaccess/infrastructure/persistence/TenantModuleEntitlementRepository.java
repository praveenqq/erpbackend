package com.yourcompany.erp.platform.moduleaccess.infrastructure.persistence;

import com.yourcompany.erp.platform.moduleaccess.domain.ModuleAccessStatus;
import com.yourcompany.erp.platform.moduleaccess.domain.ModuleCode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TenantModuleEntitlementRepository
        extends JpaRepository<TenantModuleEntitlementJpaEntity, UUID> {

    Optional<TenantModuleEntitlementJpaEntity> findByTenantIdAndModuleCode(UUID tenantId, ModuleCode moduleCode);

    List<TenantModuleEntitlementJpaEntity> findByTenantId(UUID tenantId);

    @Query("SELECT e.moduleCode, COUNT(DISTINCT e.tenantId) FROM TenantModuleEntitlementJpaEntity e "
            + "WHERE e.status IN :statuses GROUP BY e.moduleCode ORDER BY e.moduleCode")
    List<Object[]> countTenantsByModuleStatus(
            @org.springframework.data.repository.query.Param("statuses")
            List<ModuleAccessStatus> statuses);
}
