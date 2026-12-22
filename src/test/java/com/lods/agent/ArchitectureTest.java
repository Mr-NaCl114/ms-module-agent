package com.lods.agent;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaMethod;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.lang.ArchCondition;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.lang.ConditionEvents;
import com.tngtech.archunit.lang.SimpleConditionEvent;
import org.apache.ibatis.annotations.Mapper;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.methods;

class ArchitectureTest {

    private final JavaClasses classes = new ClassFileImporter()
            .importPackages("com.lods.agent");

    @Test
    void coreRemainsIndependentFromFrameworkAndOuterLayers() {
        ArchRule rule = noClasses()
                .that().resideInAPackage("com.lods.agent.core..")
                .and().resideOutsideOfPackage("com.lods.agent.core.assembler..")
                .should().dependOnClassesThat().resideInAnyPackage(
                        "org.springframework..",
                        "com.baomidou..",
                        "com.lods.agent.application..",
                        "com.lods.agent.domain..",
                        "com.lods.agent.infrastructure..",
                        "com.lods.agent.interfaces..");
        rule.check(classes);
    }

    @Test
    void myBatisMappersOnlyLiveInRepoMapperPackage() {
        ArchRule rule = noClasses()
                .that().areAnnotatedWith(Mapper.class)
                .should().resideOutsideOfPackage("com.lods.agent.infrastructure.repo.mapper");
        rule.allowEmptyShould(true).check(classes);
    }

    @Test
    void applicationAndDomainDoNotDependOnRepoMappers() {
        ArchRule rule = noClasses()
                .that().resideInAnyPackage(
                        "com.lods.agent.application..",
                        "com.lods.agent.domain..")
                .should().dependOnClassesThat()
                .resideInAPackage("com.lods.agent.infrastructure.repo.mapper..");
        rule.check(classes);
    }

    @Test
    void jdbcAndSpringAiJdbcAccessOnlyLivesInRepoLayer() {
        ArchRule rule = noClasses()
                .that().resideOutsideOfPackage("com.lods.agent.infrastructure.repo..")
                .and().haveSimpleNameNotEndingWith("Test")
                .and().haveSimpleNameNotEndingWith("Tests")
                .should().dependOnClassesThat().resideInAnyPackage(
                        "java.sql..",
                        "javax.sql..",
                        "org.springframework.jdbc..",
                        "org.springframework.ai.session.jdbc..");
        rule.check(classes);
    }

    @Test
    void domainDoesNotDependOnApplicationOrInterfaces() {
        ArchRule rule = noClasses()
                .that().resideInAPackage("com.lods.agent.domain..")
                .should().dependOnClassesThat().resideInAnyPackage(
                        "com.lods.agent.application..",
                        "com.lods.agent.interfaces..");
        rule.check(classes);
    }

    @Test
    void applicationDoesNotDependOnInterfaceOrInfrastructure() {
        ArchRule rule = noClasses()
                .that().resideInAPackage("com.lods.agent.application..")
                .should().dependOnClassesThat().resideInAnyPackage(
                        "com.lods.agent.interfaces..",
                        "com.lods.agent.infrastructure..",
                        "org.springframework.ai..",
                        "com.baomidou..",
                        "org.apache.ibatis..");
        rule.check(classes);
    }

    @Test
    void domainContainsNoPersistenceFrameworkTypes() {
        ArchRule rule = noClasses()
                .that().resideInAPackage("com.lods.agent.domain..")
                .should().dependOnClassesThat().resideInAnyPackage(
                        "com.baomidou..",
                        "org.apache.ibatis..",
                        "org.springframework.jdbc..");
        rule.check(classes);
    }

    @Test
    void publicServiceEntrypointsUseSingleLayerCommandOrScalar() {
        ArchCondition<JavaMethod> singleParameter = singleParameter("service boundary");
        methods().that().arePublic()
                .and().areDeclaredInClassesThat().resideInAPackage("com.lods.agent.application.service..")
                .should(singleParameter).check(classes);
        methods().that().arePublic()
                .and().areDeclaredInClassesThat().resideInAPackage("com.lods.agent.domain.service..")
                .should(singleParameter).check(classes);
        methods().that().arePublic()
                .and().areDeclaredInClassesThat().resideInAPackage("com.lods.agent.infrastructure.repo..")
                .and().areDeclaredInClassesThat()
                .resideOutsideOfPackage("com.lods.agent.infrastructure.repo.mapper..")
                .and().areDeclaredInClassesThat()
                .doNotHaveFullyQualifiedName(
                        "com.lods.agent.infrastructure.repo.AgentMemorySessionRepository")
                .and().areDeclaredInClassesThat()
                .doNotHaveFullyQualifiedName(
                        "com.lods.agent.infrastructure.repo.ReasoningEffortTypeHandler")
                .should(singleParameter).check(classes);
    }

    @Test
    void everyLayerOwnsItsAssemblerPackage() {
        String[] packages = {
                "com.lods.agent.interfaces.assembler",
                "com.lods.agent.application.assembler",
                "com.lods.agent.domain.assembler",
                "com.lods.agent.infrastructure.assembler",
                "com.lods.agent.core.assembler"
        };
        for (String assemblerPackage : packages) {
            assertThat(classes.stream().map(javaClass -> javaClass.getPackageName()))
                    .as(assemblerPackage)
                    .contains(assemblerPackage);
        }
    }

    @Test
    void valueObjectsLiveUnderLayerModelPackages() {
        String[] suffixes = {
                "Command", "Query", "Result", "Request", "Response", "View", "Input",
                "Row", "Record", "Criteria", "Snapshot", "Data", "Settings",
                "Envelope", "Dto", "DTO", "Vo", "VO", "Po", "PO"
        };
        for (JavaClass type : classes) {
            if (type.getEnclosingClass().isPresent()) {
                continue;
            }
            boolean valueType = java.util.Arrays.stream(suffixes)
                    .anyMatch(type.getSimpleName()::endsWith);
            if (valueType) {
                assertThat(type.getPackageName())
                        .as(type.getName())
                        .contains(".model.");
            }
        }
    }

    private static ArchCondition<JavaMethod> singleParameter(String description) {
        return new ArchCondition<>(description + " has at most one parameter") {
            @Override
            public void check(JavaMethod method, ConditionEvents events) {
                if (method.getRawParameterTypes().size() > 1) {
                    events.add(SimpleConditionEvent.violated(
                            method, method.getFullName() + " has multiple parameters"));
                }
            }
        };
    }
}
