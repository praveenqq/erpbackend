package com.yourcompany.erp.platform.moduleaccess.domain;

import java.time.Instant;

public enum ModuleAccessStatus {
    ENABLED,
    DISABLED,
    TRIAL,
    EXPIRED,
    SUSPENDED,
    PENDING_ACTIVATION,
    PENDING_DEACTIVATION,
    GRACE_PERIOD;

    public boolean grantsAccess() {
        return this == ENABLED || this == TRIAL || this == GRACE_PERIOD;
    }

    public boolean grantsAccessAt(Instant at, Instant endsAt, Instant graceUntil) {
        if (!grantsAccess()) {
            return false;
        }
        if (endsAt != null && at.isAfter(endsAt)) {
            return graceUntil != null && at.isBefore(graceUntil);
        }
        return true;
    }
}
