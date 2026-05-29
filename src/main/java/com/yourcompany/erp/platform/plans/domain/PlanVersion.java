package com.yourcompany.erp.platform.plans.domain;

import com.yourcompany.erp.common.exception.DomainException;

import java.time.Instant;
import java.util.UUID;

public class PlanVersion {

    private final UUID id;
    private final UUID planId;
    private int version;
    private String code;
    private String name;
    private PlanStatus status;
    private Instant effectiveFrom;
    private Instant effectiveUntil;
    private Instant createdAt;
    private Instant updatedAt;

    private PlanVersion(UUID id, UUID planId, int version, String code, String name) {
        this.id = id;
        this.planId = planId;
        this.version = version;
        this.code = code;
        this.name = name;
        this.status = PlanStatus.DRAFT;
        this.createdAt = Instant.now();
        this.updatedAt = this.createdAt;
    }

    public static PlanVersion create(UUID id, UUID planId, int version, String code, String name) {
        return new PlanVersion(id, planId, version, code, name);
    }

    public static PlanVersion reconstitute(UUID id, UUID planId, int version, String code, String name,
                                           PlanStatus status, Instant effectiveFrom, Instant effectiveUntil,
                                           Instant createdAt, Instant updatedAt) {
        PlanVersion pv = new PlanVersion(id, planId, version, code, name);
        pv.status = status;
        pv.effectiveFrom = effectiveFrom;
        pv.effectiveUntil = effectiveUntil;
        pv.createdAt = createdAt;
        pv.updatedAt = updatedAt;
        return pv;
    }

    public void publish(Instant effectiveFrom) {
        if (status != PlanStatus.DRAFT) {
            throw DomainException.of("Only draft plan versions can be published");
        }
        this.status = PlanStatus.ACTIVE;
        this.effectiveFrom = effectiveFrom != null ? effectiveFrom : Instant.now();
        touch();
    }

    public void deprecate(Instant effectiveUntil) {
        if (status != PlanStatus.ACTIVE) {
            throw DomainException.of("Only active plan versions can be deprecated");
        }
        this.status = PlanStatus.DEPRECATED;
        this.effectiveUntil = effectiveUntil != null ? effectiveUntil : Instant.now();
        touch();
    }

    public boolean isActiveAt(Instant at) {
        if (status != PlanStatus.ACTIVE) {
            return false;
        }
        if (effectiveFrom != null && at.isBefore(effectiveFrom)) {
            return false;
        }
        return effectiveUntil == null || !at.isAfter(effectiveUntil);
    }

    public boolean acceptsNewSubscriptions() {
        return status == PlanStatus.ACTIVE && (effectiveUntil == null || effectiveUntil.isAfter(Instant.now()));
    }

    private void touch() {
        this.updatedAt = Instant.now();
    }

    public UUID getId() { return id; }
    public UUID getPlanId() { return planId; }
    public int getVersion() { return version; }
    public String getCode() { return code; }
    public String getName() { return name; }
    public PlanStatus getStatus() { return status; }
    public Instant getEffectiveFrom() { return effectiveFrom; }
    public Instant getEffectiveUntil() { return effectiveUntil; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
