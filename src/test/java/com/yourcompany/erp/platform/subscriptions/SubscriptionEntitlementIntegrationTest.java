package com.yourcompany.erp.platform.subscriptions;

import com.yourcompany.erp.platform.moduleaccess.infrastructure.persistence.TenantModuleEntitlementRepository;
import com.yourcompany.erp.platform.subscriptions.domain.SubscriptionStatus;
import com.yourcompany.erp.platform.plans.infrastructure.persistence.PlanModuleEntitlementRepository;
import com.yourcompany.erp.platform.plans.infrastructure.persistence.PlanRepository;
import com.yourcompany.erp.platform.plans.infrastructure.persistence.PlanVersionRepository;
import com.yourcompany.erp.platform.subscriptions.infrastructure.persistence.SubscriptionRepository;
import com.yourcompany.erp.platform.tenants.application.usecase.CreateTenantUseCase;
import com.yourcompany.erp.platform.tenants.domain.TenantType;
import com.yourcompany.erp.testsupport.TestPlanFixtures;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class SubscriptionEntitlementIntegrationTest {

    @Autowired
    private CreateTenantUseCase createTenantUseCase;
    @Autowired
    private PlanRepository planRepository;
    @Autowired
    private PlanVersionRepository planVersionRepository;
    @Autowired
    private PlanModuleEntitlementRepository planModuleEntitlementRepository;
    @Autowired
    private SubscriptionRepository subscriptionRepository;
    @Autowired
    private TenantModuleEntitlementRepository entitlementRepository;

    @BeforeEach
    void seedPlan() {
        TestPlanFixtures.ensureStandardPlan(planRepository, planVersionRepository, planModuleEntitlementRepository);
    }

    @Test
    void provisioningCreatesTrialSubscriptionAndEntitlements() {
        String slug = "acme-" + UUID.randomUUID().toString().substring(0, 8);
        var tenant = createTenantUseCase.execute(
                "Acme Corp", "Acme", slug,
                TenantType.TRIAL, "IN", "INR", "Asia/Kolkata", "en-IN", "admin@" + slug + ".test");

        var subscription = subscriptionRepository.findCurrentByTenantId(tenant.getId()).orElseThrow();
        assertEquals(SubscriptionStatus.TRIALING, subscription.getStatus());
        assertFalse(entitlementRepository.findByTenantId(tenant.getId()).isEmpty());
    }
}
