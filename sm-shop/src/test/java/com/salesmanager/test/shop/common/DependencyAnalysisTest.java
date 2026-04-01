package com.salesmanager.test.shop.common;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

@AnalyzeClasses(
        packages = "com.salesmanager",
        importOptions = ImportOption.DoNotIncludeTests.class
)
public class DependencyAnalysisTest {

    @ArchTest
    static final ArchRule facade_should_not_call_repository_directly =
            noClasses()
                    .that().resideInAPackage("..shop.store.facade..")
                    .should().dependOnClassesThat()
                    .resideInAPackage("..core.business.repository..");

    @ArchTest
    static final ArchRule api_should_go_through_facade =
            noClasses()
                    .that().resideInAPackage("..shop.store.api..")
                    .should().dependOnClassesThat()
                    .resideInAPackage("..core.business.services..");
}