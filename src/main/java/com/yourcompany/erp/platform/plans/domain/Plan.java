package com.yourcompany.erp.platform.plans.domain;

import com.yourcompany.erp.common.exception.DomainException;

import java.time.Instant;
import java.util.UUID;

public class Plan {

    private final UUID id;
    private String code;
    private String name;
    private String description;
    private PlanVisibility visibility;
    private PlanStatus status;
    private PlanType planType;
    private boolean isPublic;
    private boolean isCustom;
    private Integer trialDays;
    private int currentVersion;
    private Instant createdAt;
    private Instant updatedAt;

    private Plan(UUID id, String code, String name) {
        this.id = id;
        this.code = code;
        this.name = name;
        this.visibility = PlanVisibility.PUBLIC;
        this.status = PlanStatus.DRAFT;
        this.planType = PlanType.STANDARD;
        this.isPublic = true;
        this.currentVersion = 1;
        this.createdAt = Instant.now();
        this.updatedAt = this.createdAt;
    }

    public static Plan create(UUID id, String code, String name, PlanType type, PlanVisibility visibility) {
        Plan plan = new Plan(id, code, name);
        plan.planType = type;
        plan.visibility = visibility;
        plan.isPublic = visibility == PlanVisibility.PUBLIC;
        plan.isCustom = type == PlanType.CUSTOM || type == PlanType.ENTERPRISE;
        return plan;
    }

    public static Plan reconstitute(UUID id, String code, String name, String description,
                                    PlanVisibility visibility, PlanStatus status, PlanType planType,
                                    boolean isPublic, boolean isCustom, Integer trialDays, int currentVersion,
                                    Instant createdAt, Instant updatedAt) {
        Plan plan = new Plan(id, code, name);
        plan.description = description;
        plan.visibility = visibility;
        plan.status = status;
        plan.planType = planType;
        plan.isPublic = isPublic;
        plan.isCustom = isCustom;
        plan.trialDays = trialDays;
        plan.currentVersion = currentVersion;
        plan.createdAt = createdAt;
        plan.updatedAt = updatedAt;
        return plan;
    }

    public void updateProfile(String name, String description, PlanVisibility visibility, Integer trialDays) {
        assertEditable();
        this.name = name;
        this.description = description;
        this.visibility = visibility;
        this.isPublic = visibility == PlanVisibility.PUBLIC;
        this.trialDays = trialDays;
        touch();
    }

    public void publish() {
        if (status != PlanStatus.DRAFT && status != PlanStatus.DEPRECATED) {
            throw DomainException.of("Only draft or deprecated plans can be published");
        }
        this.status = PlanStatus.ACTIVE;
        touch();
    }

    public void deprecate() {
        if (status != PlanStatus.ACTIVE) {
            throw DomainException.of("Only active plans can be deprecated");
        }
        this.status = PlanStatus.DEPRECATED;
        touch();
    }

    public void archive() {
        if (status == PlanStatus.ARCHIVED) {
            throw DomainException.of("Plan already archived");
        }
        this.status = PlanStatus.ARCHIVED;
        touch();
    }

    public void incrementVersion() {
        this.currentVersion++;
        touch();
    }

    public boolean acceptsNewSubscriptions() {
        return status == PlanStatus.ACTIVE;
    }

    private void assertEditable() {
        if (status == PlanStatus.ARCHIVED) {
            throw DomainException.of("Archived plans cannot be edited");
        }
    }

    private void touch() {
        this.updatedAt = Instant.now();
    }

    public UUID getId() { return id; }
    public String getCode() { return code; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public PlanVisibility getVisibility() { return visibility; }
    public PlanStatus getStatus() { return status; }
    public PlanType getPlanType() { return planType; }
    public boolean isPublic() { return isPublic; }
    public boolean isCustom() { return isCustom; }
    public Integer getTrialDays() { return trialDays; }
    public int getCurrentVersion() { return currentVersion; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
