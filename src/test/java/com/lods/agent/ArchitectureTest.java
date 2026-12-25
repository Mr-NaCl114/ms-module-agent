package com.lods.agent;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.*;

/**
 * Agent 模块分层依赖门禁。
 */
@AnalyzeClasses(
        packages = "com.lods.agent",
        importOptions = ImportOption.DoNotIncludeTests.class)
class ArchitectureTest {

    @ArchTest
    static final ArchRule core_is_independent_from_outer_layers =
            noClasses()
                    .that()
                    .resideInAPackage("..core..")
                    .and()
                    .resideOutsideOfPackage("..core.assembler..")
                    .should()
                    .dependOnClassesThat()
                    .resideInAnyPackage(
                            "org.springframework..",
                            "org.apache.ibatis..",
                            "..application..",
                            "..domain..",
                            "..infrastructure..",
                            "..interfaces..");

    @ArchTest
    static final ArchRule spring_ai_types_stay_in_infrastructure_springai =
            noClasses()
                    .that()
                    .resideInAPackage("com.lods.agent..")
                    .and()
                    .resideOutsideOfPackage("..infrastructure.springai..")
                    .should()
                    .dependOnClassesThat()
                    .resideInAnyPackage("org.springframework.ai..");

    @ArchTest
    static final ArchRule application_does_not_depend_on_interface_or_infrastructure =
            noClasses()
                    .that()
                    .resideInAPackage("..application..")
                    .should()
                    .dependOnClassesThat()
                    .resideInAnyPackage("..interfaces..", "..infrastructure..");

    @ArchTest
    static final ArchRule domain_does_not_depend_on_outer_layers =
            noClasses()
                    .that()
                    .resideInAPackage("..domain..")
                    .should()
                    .dependOnClassesThat()
                    .resideInAnyPackage("..application..", "..infrastructure..", "..interfaces..");

    @ArchTest
    static final ArchRule mybatis_mappers_stay_in_repo_mapper_package =
            classes()
                    .that()
                    .areAnnotatedWith(org.apache.ibatis.annotations.Mapper.class)
                    .should()
                    .resideInAPackage("..infrastructure.repo.mapper..");

    @ArchTest
    static final ArchRule transactions_stay_in_application_layer =
            noMethods()
                    .that()
                    .areDeclaredInClassesThat()
                    .resideInAPackage("..infrastructure..")
                    .should()
                    .beAnnotatedWith(org.springframework.transaction.annotation.Transactional.class);
}
