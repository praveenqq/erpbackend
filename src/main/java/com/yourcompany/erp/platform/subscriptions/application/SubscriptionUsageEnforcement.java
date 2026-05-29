package com.yourcompany.erp.platform.subscriptions.application;

import com.yourcompany.erp.platform.subscriptions.domain.UsageCounterCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class SubscriptionUsageEnforcement {

    private final SubscriptionUsageService usageService;

    public void beforeUserCreated(UUID tenantId) {
        usageService.assertWithinTenantLimit(tenantId, UsageCounterCode.MAX_USERS);
    }

    public void afterUserCreated(UUID tenantId) {
        usageService.recordUsage(tenantId, UsageCounterCode.MAX_USERS, 1, "USER_CREATED");
    }

    public void beforeCompanyCreated(UUID tenantId) {
        usageService.assertWithinTenantLimit(tenantId, UsageCounterCode.MAX_COMPANIES);
    }

    public void afterCompanyCreated(UUID tenantId) {
        usageService.recordUsage(tenantId, UsageCounterCode.MAX_COMPANIES, 1, "COMPANY_CREATED");
    }

    public void beforeExpenseCreated(UUID tenantId) {
        usageService.assertWithinTenantLimit(tenantId, UsageCounterCode.MAX_EXPENSE_CLAIMS_MONTHLY);
    }

    public void afterExpenseCreated(UUID tenantId) {
        usageService.recordUsage(tenantId, UsageCounterCode.MAX_EXPENSE_CLAIMS_MONTHLY, 1, "EXPENSE_SUBMITTED");
    }

    public void beforeEmployeeCreated(UUID tenantId) {
        usageService.assertWithinTenantLimit(tenantId, UsageCounterCode.MAX_EMPLOYEES);
    }

    public void afterEmployeeCreated(UUID tenantId) {
        usageService.recordUsage(tenantId, UsageCounterCode.MAX_EMPLOYEES, 1, "EMPLOYEE_CREATED");
    }

    public void beforeBranchCreated(UUID tenantId) {
        usageService.assertWithinTenantLimit(tenantId, UsageCounterCode.MAX_BRANCHES);
    }

    public void afterBranchCreated(UUID tenantId) {
        usageService.recordUsage(tenantId, UsageCounterCode.MAX_BRANCHES, 1, "BRANCH_CREATED");
    }
}
