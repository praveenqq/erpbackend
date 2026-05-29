package com.yourcompany.erp.platform.tenants.infrastructure.observability;

import com.yourcompany.erp.platform.provisioning.infrastructure.persistence.TenantProvisioningJobRepository;
import com.yourcompany.erp.platform.tenants.domain.TenantStatus;
import com.yourcompany.erp.platform.tenants.domain.TenantSetupStatus;
import com.yourcompany.erp.platform.tenants.infrastructure.persistence.TenantRepository;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Tags;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

@Component
@RequiredArgsConstructor
public class TenantMetricsRecorder {

    private final MeterRegistry meterRegistry;
    private final TenantRepository tenantRepository;
    private final TenantProvisioningJobRepository provisioningJobRepository;

    @PostConstruct
    void registerGauges() {
        for (TenantStatus status : TenantStatus.values()) {
            AtomicLong holder = new AtomicLong();
            meterRegistry.gauge("erp.tenants.by_status",
                    Tags.of("status", status.name()),
                    holder,
                    h -> {
                        h.set(tenantRepository.countByStatus(status));
                        return h.get();
                    });
        }
        meterRegistry.gauge("erp.tenants.provisioning_failed",
                provisioningJobRepository,
                r -> r.countByStatus(TenantSetupStatus.FAILED));
    }

    public void recordTenantRequest(UUID tenantId, int statusCode) {
        String outcome = statusCode >= 500 ? "error" : statusCode >= 400 ? "client_error" : "success";
        meterRegistry.counter("erp.tenant.requests",
                Tags.of("tenant_id", tenantId.toString(), "outcome", outcome)).increment();
    }

    public void recordProvisioningFailure(UUID tenantId) {
        meterRegistry.counter("erp.tenant.provisioning.failures",
                Tags.of("tenant_id", tenantId.toString())).increment();
    }
}
