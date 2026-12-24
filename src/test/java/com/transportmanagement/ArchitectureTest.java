package com.transportmanagement;

import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAPackage;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;
import jakarta.persistence.Entity;

/** Dependencies point inwards: adapters, then application, then domain. */
@AnalyzeClasses(packages = "com.transportmanagement", importOptions = ImportOption.DoNotIncludeTests.class)
class ArchitectureTest {

    @ArchTest
    static final ArchRule domainIsPlainJava = classes().that().resideInAPackage("..domain..")
            .should().onlyDependOnClassesThat()
            .resideInAnyPackage("java..", "lombok..", "com.transportmanagement..domain..");

    @ArchTest
    static final ArchRule applicationIgnoresAdapters = noClasses().that().resideInAPackage("..application..")
            .should().dependOnClassesThat().resideInAnyPackage("..adapter..", "com.transportmanagement.api..",
                    "jakarta..", "org.hibernate..",
                    "org.springframework.data..", "org.springframework.web..", "org.springframework.http..");

    @ArchTest
    static final ArchRule portsAreInterfacesOrRecords = classes().that().resideInAPackage("..application.port..")
            .should().beInterfaces().orShould().beRecords();

    @ArchTest
    static final ArchRule drivingAdaptersUseDrivingPorts = noClasses().that().resideInAPackage("..adapter.driving..")
            .should().dependOnClassesThat().resideInAnyPackage("..adapter.driven..", "..port.driven..");

    @ArchTest
    static final ArchRule drivenAdaptersIgnoreDrivingSide = noClasses().that().resideInAPackage("..adapter.driven..")
            .should().dependOnClassesThat().resideInAnyPackage("..adapter.driving..", "..port.driving..",
                    "com.transportmanagement.api..");

    @ArchTest
    static final ArchRule entitiesStayInPersistence = classes().that().areAnnotatedWith(Entity.class)
            .should().resideInAPackage("..adapter.driven.persistence..")
            .andShould().onlyHaveDependentClassesThat(resideInAPackage("..adapter.driven.persistence.."));

    @ArchTest
    static final ArchRule modulesAreAcyclic =
            slices().matching("com.transportmanagement.(*)..").should().beFreeOfCycles();

    /** Another module sees the use cases and the domain of points, never how they are stored or served. */
    @ArchTest
    static final ArchRule pointsAreUsedThroughTheirPorts = noClasses().that().resideOutsideOfPackage("..point..")
            .should().dependOnClassesThat()
            .resideInAnyPackage("..point.adapter..", "..point.application.port.driven..");

    @ArchTest
    static final ArchRule noHandWrittenJdbc = noClasses()
            .should().dependOnClassesThat().resideInAnyPackage("org.springframework.jdbc..", "java.sql..");
}
