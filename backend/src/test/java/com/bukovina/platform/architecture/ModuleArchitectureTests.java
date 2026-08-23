package com.bukovina.platform.architecture;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

@AnalyzeClasses(packages = "com.bukovina.platform")
class ModuleArchitectureTests {

  @ArchTest
  static final ArchRule INFRASTRUCTURE_MUST_NOT_DEPEND_ON_FUNCTIONAL_MODULES =
      noClasses()
          .that()
          .resideInAPackage("..infrastructure..")
          .should()
          .dependOnClassesThat()
          .resideInAnyPackage(
              "..accommodation..", "..tourism..", "..authentication..", "..notification..")
          .allowEmptyShould(true);

  @ArchTest
  static final ArchRule ACCOMMODATION_MUST_NOT_DEPEND_ON_TOURISM =
      noClasses()
          .that()
          .resideInAPackage("..accommodation..")
          .should()
          .dependOnClassesThat()
          .resideInAPackage("..tourism..")
          .allowEmptyShould(true);

  @ArchTest
  static final ArchRule TOURISM_MUST_NOT_DEPEND_ON_ACCOMMODATION =
      noClasses()
          .that()
          .resideInAPackage("..tourism..")
          .should()
          .dependOnClassesThat()
          .resideInAPackage("..accommodation..")
          .allowEmptyShould(true);

  @ArchTest
  static final ArchRule CONTROLLERS_MUST_NOT_DEPEND_ON_DAOS =
      noClasses()
          .that()
          .resideInAPackage("..controller..")
          .should()
          .dependOnClassesThat()
          .resideInAPackage("com.bukovina.platform..dao..");

  @ArchTest
  static final ArchRule DAOS_MUST_NOT_DEPEND_ON_SERVICES =
      noClasses()
          .that()
          .resideInAPackage("..dao..")
          .should()
          .dependOnClassesThat()
          .resideInAPackage("..service..");

  @ArchTest
  static final ArchRule SERVICES_MUST_NOT_ACCESS_JDBC_DIRECTLY =
      noClasses()
          .that()
          .haveSimpleNameEndingWith("Service")
          .should()
          .dependOnClassesThat()
          .resideInAnyPackage("org.springframework.jdbc..", "java.sql..");

  @ArchTest
  static final ArchRule TOURISM_SERVICES_MUST_NOT_ACCESS_PERSISTENCE_OR_WEB_TYPES =
      noClasses()
          .that()
          .resideInAnyPackage("..tourism.activity.service..", "..tourism.startour.service..")
          .should()
          .dependOnClassesThat()
          .resideInAnyPackage(
              "org.springframework.jdbc..", "java.sql..", "org.springframework.web..");

  @ArchTest
  static final ArchRule TOURISM_DAOS_MUST_NOT_DEPEND_ON_DTOS =
      noClasses()
          .that()
          .resideInAnyPackage("..tourism.activity.dao..", "..tourism.startour.dao..")
          .should()
          .dependOnClassesThat()
          .resideInAnyPackage("..tourism.activity.dto..", "..tourism.startour.dto..");

  @ArchTest
  static final ArchRule TOURISM_MODELS_MUST_NOT_DEPEND_ON_DTOS =
      noClasses()
          .that()
          .resideInAnyPackage("..tourism.activity.model..", "..tourism.startour.model..")
          .should()
          .dependOnClassesThat()
          .resideInAnyPackage("..tourism.activity.dto..", "..tourism.startour.dto..");

  @ArchTest
  static final ArchRule ROUTING_MUST_NOT_DEPEND_ON_FEATURE_MODULES =
      noClasses()
          .that()
          .resideInAPackage("..tourism.routing..")
          .should()
          .dependOnClassesThat()
          .resideInAnyPackage("..tourism.activity..", "..tourism.startour..");

  @ArchTest
  static final ArchRule ROUTING_SERVICES_MUST_NOT_ACCESS_PERSISTENCE_OR_WEB_TYPES =
      noClasses()
          .that()
          .resideInAPackage("..tourism.routing.service..")
          .should()
          .dependOnClassesThat()
          .resideInAnyPackage(
              "org.springframework.jdbc..", "java.sql..", "org.springframework.web..");

  @ArchTest
  static final ArchRule ROUTING_MODELS_AND_PORTS_MUST_NOT_DEPEND_ON_IMPLEMENTATION_LAYERS =
      noClasses()
          .that()
          .resideInAnyPackage("..tourism.routing.model..", "..tourism.routing.port..")
          .should()
          .dependOnClassesThat()
          .resideInAnyPackage(
              "..tourism.routing.adapter..",
              "..tourism.routing.config..",
              "..tourism.routing.dao..",
              "..tourism.routing.ratelimit..",
              "..tourism.routing.service..");

  @ArchTest
  static final ArchRule ROUTING_DAO_MUST_REMAIN_INSIDE_ROUTING_MODULE =
      noClasses()
          .that()
          .resideOutsideOfPackage("..tourism.routing..")
          .should()
          .dependOnClassesThat()
          .resideInAPackage("..tourism.routing.dao..");

  @ArchTest
  static final ArchRule APPLICATION_LAYERS_MUST_NOT_DEPEND_ON_RATE_LIMIT_ADAPTERS =
      noClasses()
          .that()
          .resideInAnyPackage("..controller..", "..service..")
          .should()
          .dependOnClassesThat()
          .resideInAnyPackage(
              "..authentication.adapter.ratelimit..",
              "..accommodation.booking.ratelimit.inmemory..",
              "..accommodation.booking.ratelimit.redis..",
              "..infrastructure.ratelimit.redis..",
              "..tourism.routing.ratelimit.inmemory..",
              "..tourism.routing.ratelimit.redis..");

  @ArchTest
  static final ArchRule NOTIFICATION_MODELS_AND_PORTS_MUST_NOT_DEPEND_ON_IMPLEMENTATION_LAYERS =
      noClasses()
          .that()
          .resideInAnyPackage("..notification.model..", "..notification.port..")
          .should()
          .dependOnClassesThat()
          .resideInAnyPackage(
              "..notification.adapter..",
              "..notification.config..",
              "..notification.dao..",
              "..notification.security..",
              "..notification.service..");

  @ArchTest
  static final ArchRule NOTIFICATION_DAOS_MUST_REMAIN_INSIDE_NOTIFICATION_MODULE =
      noClasses()
          .that()
          .resideOutsideOfPackage("..notification..")
          .should()
          .dependOnClassesThat()
          .resideInAPackage("..notification.dao..");

  @ArchTest
  static final ArchRule GUESTHOUSE_DAO_MUST_REMAIN_INSIDE_GUESTHOUSE_MODULE =
      noClasses()
          .that()
          .resideOutsideOfPackage("..accommodation.guesthouse..")
          .should()
          .dependOnClassesThat()
          .resideInAPackage("..accommodation.guesthouse.dao..");

  @ArchTest
  static final ArchRule BOOKING_DAO_MUST_REMAIN_INSIDE_BOOKING_MODULE =
      noClasses()
          .that()
          .resideOutsideOfPackage("..accommodation.booking..")
          .should()
          .dependOnClassesThat()
          .resideInAPackage("..accommodation.booking.dao..");

  @ArchTest
  static final ArchRule TOP_LEVEL_PACKAGES_MUST_BE_FREE_OF_CYCLES =
      slices().matching("com.bukovina.platform.(*)..").should().beFreeOfCycles();
}
