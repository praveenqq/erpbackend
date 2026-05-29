package com.yourcompany.erp.platform.superadmin.application;

import com.yourcompany.erp.common.exception.BusinessException;
import com.yourcompany.erp.common.pagination.PageResponse;
import com.yourcompany.erp.platform.superadmin.domain.SuperAdminActionType;
import com.yourcompany.erp.platform.superadmin.infrastructure.persistence.SuperAdminActionJpaEntity;
import com.yourcompany.erp.platform.superadmin.infrastructure.persistence.SuperAdminActionRepository;
import com.yourcompany.erp.platform.superadmin.infrastructure.persistence.TenantStatusHistoryJpaEntity;
import com.yourcompany.erp.platform.superadmin.infrastructure.persistence.TenantStatusHistoryRepository;
import com.yourcompany.erp.platform.tenants.application.TenantService;
import com.yourcompany.erp.platform.tenants.application.readmodel.TenantSummaryQueryService;
import com.yourcompany.erp.platform.tenants.application.readmodel.TenantSummaryProjection;
import com.yourcompany.erp.platform.tenants.domain.Tenant;
import com.yourcompany.erp.platform.tenants.domain.TenantStatus;
import com.yourcompany.erp.platform.tenants.domain.TenantType;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SuperAdminTenantService {

    private final TenantService tenantService;
    private final TenantSummaryQueryService tenantSummaryQueryService;
    private final SuperAdminActionRecorder actionRecorder;
    private final TenantStatusHistoryRecorder statusHistoryRecorder;
    private final TenantStatusHistoryRepository statusHistoryRepository;

    @Transactional(readOnly = true)
    public PageResponse<Tenant> list(String query, TenantStatus status, Pageable pageable) {
        return tenantService.search(query, status, pageable);
    }

    @Transactional(readOnly = true)
    public Tenant getDetail(UUID tenantId) {
        return tenantService.getById(tenantId);
    }

    @Transactional(readOnly = true)
    public TenantSummaryProjection getSummary(UUID tenantId) {
        return tenantSummaryQueryService.getSummary(tenantId);
    }

    @Transactional
    public Tenant create(String legalName, String displayName, String slug, TenantType type,
                         String countryCode, String currency, String timezone, String locale,
                         String primaryContactEmail, UUID actorId) {
        Tenant tenant = tenantService.create(legalName, displayName, slug, type,
                countryCode, currency, timezone, locale, primaryContactEmail);
        actionRecorder.record(actorId, SuperAdminActionType.TENANT_CREATED, tenant.getId(),
                "TENANT", tenant.getId(), null, null, tenant.getStatus().name());
        statusHistoryRecorder.record(tenant.getId(), null, tenant.getStatus().name(), actorId, "Created");
        return tenant;
    }

    @Transactional
    public Tenant updateStatus(UUID tenantId, TenantStatus newStatus, String reason, UUID actorId) {
        if (reason == null || reason.isBlank()) {
            throw new BusinessException("REASON_REQUIRED", "Reason is required for tenant status change");
        }
        Tenant tenant = tenantService.getById(tenantId);
        String oldStatus = tenant.getStatus().name();
        Tenant updated = switch (newStatus) {
            case ACTIVE -> tenant.getStatus() == TenantStatus.SUSPENDED
                    ? tenantService.resume(tenantId) : tenantService.activate(tenantId);
            case SUSPENDED -> tenantService.suspend(tenantId, reason);
            case CANCELLED -> tenantService.cancel(tenantId, reason);
            case ARCHIVED -> tenantService.archive(tenantId);
            default -> throw new BusinessException("INVALID_STATUS", "Unsupported status transition: " + newStatus);
        };
        actionRecorder.record(actorId, SuperAdminActionType.TENANT_STATUS_CHANGED, tenantId,
                "TENANT", tenantId, reason, oldStatus, updated.getStatus().name());
        statusHistoryRecorder.record(tenantId, oldStatus, updated.getStatus().name(), actorId, reason);
        return updated;
    }

    @Transactional(readOnly = true)
    public PageResponse<TenantStatusHistoryJpaEntity> getStatusHistory(UUID tenantId, Pageable pageable) {
        var page = statusHistoryRepository.findByTenantIdOrderByCreatedAtDesc(tenantId, pageable);
        return new PageResponse<>(page.getContent(), page.getNumber(), page.getSize(),
                page.getTotalElements(), page.getTotalPages());
    }
}
