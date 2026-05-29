package com.yourcompany.erp.platform.provisioning.domain;

public enum TenantSetupStep {
    COMPANY_PROFILE,
    BRANCHES,
    DEPARTMENTS,
    DESIGNATIONS,
    COST_CENTRES,
    APPROVAL_HIERARCHY,
    EMPLOYEE_IMPORT;

    public boolean isBlocking() {
        return this == COMPANY_PROFILE || this == DEPARTMENTS;
    }
}
