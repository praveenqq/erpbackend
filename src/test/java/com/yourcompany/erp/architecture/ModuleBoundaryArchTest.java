package com.yourcompany.erp.architecture;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.lang.ArchRule;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

class ModuleBoundaryArchTest {

    private static JavaClasses classes;

    private static final String[] BUSINESS_MODULES = {
            "expenses", "employees", "leave", "attendance", "payroll",
            "requisitions", "procurement", "finance", "invoices", "reports", "hcm"
    };

    @BeforeAll
    static void importClasses() {
        classes = new ClassFileImporter().importPackages("com.yourcompany.erp");
    }

    @Test
    void businessModules_mustNotAccessForeignInfrastructure() {
        for (String sourceModule : BUSINESS_MODULES) {
            for (String targetModule : BUSINESS_MODULES) {
                if (sourceModule.equals(targetModule)) {
                    continue;
                }
                ArchRule rule = noClasses()
                        .that().resideInAPackage("..modules." + sourceModule + "..")
                        .should().accessClassesThat()
                        .resideInAPackage("..modules." + targetModule + ".infrastructure..")
                        .allowEmptyShould(true);
                rule.check(classes);
            }
        }
    }

    @Test
    void apiLayer_mustNotAccessInfrastructure() {
        ArchRule rule = noClasses()
                .that().resideInAPackage("..modules..api..")
                .should().accessClassesThat().resideInAPackage("..infrastructure..");
        rule.check(classes);
    }

    @Test
    void apiLayer_mustNotAccessRepositories() {
        ArchRule rule = noClasses()
                .that().resideInAPackage("..modules..api..")
                .should().accessClassesThat().haveNameMatching(".*Repository");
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
