package com.yourcompany.erp.architecture;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.lang.ArchRule;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

class PlatformBoundaryArchTest {

    private static JavaClasses classes;

    private static final String[] PLATFORM_MODULES = {
            "tenants", "plans", "subscriptions", "moduleaccess", "provisioning",
            "superadmin", "audit", "workflow", "notifications", "documents",
            "files", "numbering", "settings", "messaging"
    };

    @BeforeAll
    static void importClasses() {
        classes = new ClassFileImporter()
                .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
                .importPackages("com.yourcompany.erp");
    }

    @Test
    void platformModules_mustNotAccessForeignInfrastructure() {
        for (String sourceModule : PLATFORM_MODULES) {
            for (String targetModule : PLATFORM_MODULES) {
                if (sourceModule.equals(targetModule)) {
                    continue;
                }
                ArchRule rule = noClasses()
                        .that().resideInAPackage("..platform." + sourceModule + "..")
                        .and().resideOutsideOfPackage("..platform." + sourceModule + ".infrastructure..")
                        .and().resideOutsideOfPackage("..platform." + sourceModule + ".internal..")
                        .should().accessClassesThat()
                        .resideInAPackage("..platform." + targetModule + ".infrastructure..")
                        .allowEmptyShould(true);
                rule.check(classes);
            }
        }
    }

    @Test
    void tenancy_mustNotAccessPlatformInfrastructure() {
        ArchRule rule = noClasses()
                .that().resideInAPackage("..tenancy..")
                .should().accessClassesThat().resideInAPackage("..platform..infrastructure..");
        rule.check(classes);
    }

    @Test
    void businessModules_mustNotAccessPlatformInfrastructure() {
        ArchRule rule = noClasses()
                .that().resideInAPackage("..modules..")
                .and().resideOutsideOfPackage("..modules..infrastructure..")
                .should().accessClassesThat().resideInAPackage("..platform..infrastructure..");
        rule.check(classes);
    }
}
