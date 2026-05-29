package com.yourcompany.erp.architecture;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.lang.ArchRule;
import com.yourcompany.erp.modules.expenses.infrastructure.persistence.ExpenseClaimRepository;
import com.yourcompany.erp.sharedkernel.persistence.TenantScopedRepository;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TenantIsolationArchTest {

    private static JavaClasses mainClasses;

    @BeforeAll
    static void importClasses() {
        mainClasses = new ClassFileImporter()
                .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
                .importPackages("com.yourcompany.erp");
    }

    @Test
    void expenseRepository_extendsTenantScopedContract() {
        assertTrue(TenantScopedRepository.class.isAssignableFrom(ExpenseClaimRepository.class));
    }

    @Test
    void tenantScopedRepositories_resideInInfrastructure() {
        ArchRule rule = classes()
                .that().implement(TenantScopedRepository.class)
                .should().resideInAPackage("..infrastructure.persistence..")
                .allowEmptyShould(true);
        rule.check(mainClasses);
    }

    @Test
    void tenancyMainSources_doNotDependOnBusinessModules() {
        ArchRule rule = classes()
                .that().resideInAPackage("com.yourcompany.erp.tenancy..")
                .should().onlyDependOnClassesThat()
                .resideInAnyPackage(
                        "com.yourcompany.erp.tenancy..",
                        "com.yourcompany.erp.common..",
                        "com.yourcompany.erp.security..",
                        "com.yourcompany.erp.sharedkernel..",
                        "com.yourcompany.erp.platform.tenants..",
                        "com.yourcompany.erp.platform.tenants.internal..",
                        "com.yourcompany.erp.platform.moduleaccess..",
                        "com.yourcompany.erp.platform.moduleaccess.internal..",
                        "com.yourcompany.erp.platform.subscriptions..",
                        "com.yourcompany.erp.platform.subscriptions.internal..",
                        "com.yourcompany.erp.platform.provisioning.internal..",
                        "java..",
                        "jakarta..",
                        "org.springframework..",
                        "lombok..",
                        "org.slf4j..");
        rule.check(mainClasses);
    }
}
