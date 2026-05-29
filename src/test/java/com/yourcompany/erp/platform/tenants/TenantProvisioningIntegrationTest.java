package com.yourcompany.erp.platform.tenants;

import com.yourcompany.erp.identity.infrastructure.persistence.RoleRepository;
import com.yourcompany.erp.identity.infrastructure.persistence.UserRepository;
import com.yourcompany.erp.organization.infrastructure.persistence.CompanyRepository;
import com.yourcompany.erp.platform.provisioning.infrastructure.persistence.DocumentNumberingSeriesRepository;
import com.yourcompany.erp.platform.provisioning.infrastructure.persistence.TenantProvisioningJobRepository;
import com.yourcompany.erp.platform.plans.infrastructure.persistence.PlanModuleEntitlementRepository;
import com.yourcompany.erp.platform.plans.infrastructure.persistence.PlanRepository;
import com.yourcompany.erp.platform.plans.infrastructure.persistence.PlanVersionRepository;
import com.yourcompany.erp.platform.subscriptions.infrastructure.persistence.SubscriptionRepository;
import com.yourcompany.erp.platform.tenants.application.usecase.CreateTenantUseCase;
import com.yourcompany.erp.platform.tenants.domain.Tenant;
import com.yourcompany.erp.platform.tenants.domain.TenantSetupStatus;
import com.yourcompany.erp.platform.tenants.domain.TenantStatus;
import com.yourcompany.erp.platform.tenants.domain.TenantType;
import com.yourcompany.erp.platform.tenants.infrastructure.persistence.TenantSettingsRepository;
import com.yourcompany.erp.platform.workflow.infrastructure.persistence.WorkflowDefinitionRepository;
import com.yourcompany.erp.platform.moduleaccess.infrastructure.persistence.TenantModuleEntitlementRepository;
import com.yourcompany.erp.testsupport.TestPlanFixtures;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class TenantProvisioningIntegrationTest {

    @Autowired
    private CreateTenantUseCase createTenantUseCase;
    @Autowired
    private PlanRepository planRepository;
    @Autowired
    private PlanVersionRepository planVersionRepository;
    @Autowired
    private PlanModuleEntitlementRepository planModuleEntitlementRepository;
    @Autowired
    private CompanyRepository companyRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private RoleRepository roleRepository;
    @Autowired
    private SubscriptionRepository subscriptionRepository;
    @Autowired
    private TenantModuleEntitlementRepository entitlementRepository;
    @Autowired
    private TenantSettingsRepository tenantSettingsRepository;
    @Autowired
    private WorkflowDefinitionRepository workflowDefinitionRepository;
    @Autowired
    private DocumentNumberingSeriesRepository numberingSeriesRepository;
    @Autowired
    private TenantProvisioningJobRepository provisioningJobRepository;

    @BeforeEach
    void seedPlan() {
        TestPlanFixtures.ensureStandardPlan(planRepository, planVersionRepository, planModuleEntitlementRepository);
    }

    @Test
    void createTenant_provisionsWorkspaceEndToEnd() {
        Tenant tenant = createTenantUseCase.execute(
                "Acme Legal Ltd", "Acme", "acme-corp-" + System.nanoTime(),
                TenantType.STANDARD, "US", "USD", "UTC", "en-US",
                "admin@acme.test");

        assertEquals(TenantStatus.ACTIVE, tenant.getStatus());
        assertEquals(TenantSetupStatus.COMPLETED, tenant.getSetupStatus());
        assertNotNull(tenant.getOwnerUserId());

        assertTrue(companyRepository.findByTenantIdAndCode(tenant.getId(), "MAIN").isPresent());
        assertFalse(userRepository.findByTenantIdAndEmailIgnoreCase(tenant.getId(), "admin@acme.test").isEmpty());
        assertTrue(roleRepository.findByTenantIdAndCode(tenant.getId(), "TENANT_ADMIN").isPresent());
        assertFalse(subscriptionRepository.findFirstByTenantIdOrderByCreatedAtDesc(tenant.getId()).isEmpty());
        assertFalse(entitlementRepository.findByTenantId(tenant.getId()).isEmpty());
        assertTrue(tenantSettingsRepository.findByTenantId(tenant.getId()).isPresent());
        assertFalse(workflowDefinitionRepository.findAll().stream()
                .filter(w -> w.getTenantId().equals(tenant.getId())).toList().isEmpty());
        assertEquals(5, numberingSeriesRepository.findAll().stream()
                .filter(s -> s.getTenantId().equals(tenant.getId())).count());

        var job = provisioningJobRepository.findByTenantId(tenant.getId()).orElseThrow();
        assertEquals(TenantSetupStatus.COMPLETED, job.getStatus());
    }
}
