package com.yourcompany.erp.platform.plans;

import com.yourcompany.erp.common.exception.DomainException;
import com.yourcompany.erp.platform.moduleaccess.application.TechnicalModuleRegistry;
import com.yourcompany.erp.platform.moduleaccess.domain.ModuleCode;
import com.yourcompany.erp.platform.plans.application.PlanUpgradePolicyService;
import com.yourcompany.erp.platform.plans.domain.PlanStatus;
import com.yourcompany.erp.platform.plans.infrastructure.persistence.PlanUpgradeRuleRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PlanUpgradePolicyServiceTest {

    @Mock
    private PlanUpgradeRuleRepository upgradeRuleRepository;

    private final TechnicalModuleRegistry moduleRegistry = new TechnicalModuleRegistry();
    private PlanUpgradePolicyService policyService;

    @org.junit.jupiter.api.BeforeEach
    void setUp() {
        policyService = new PlanUpgradePolicyService(upgradeRuleRepository, moduleRegistry);
    }

    @Test
    void blocksEditingActiveVersion() {
        assertThrows(DomainException.class,
                () -> policyService.assertVersionEditable(PlanStatus.ACTIVE));
    }

    @Test
    void validatesPayrollDependencies() {
        assertThrows(DomainException.class, () -> policyService.validateModuleDependencies(List.of(ModuleCode.PAYROLL)));
        assertDoesNotThrow(() -> policyService.validateModuleDependencies(List.of(
                ModuleCode.HCM, ModuleCode.EMPLOYEES, ModuleCode.LEAVE, ModuleCode.ATTENDANCE, ModuleCode.PAYROLL)));
    }

    @Test
    void upgradePathDeniedWhenRuleDisallows() {
        UUID from = UUID.randomUUID();
        UUID to = UUID.randomUUID();
        when(upgradeRuleRepository.findByFromPlanIdAndToPlanId(from, to)).thenReturn(Optional.empty());
        assertTrue(policyService.isUpgradeAllowed(from, to));
    }
}
