package com.bukovina.platform.architecture;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

@AnalyzeClasses(packages = "com.bukovina.platform.accommodation")
class AccommodationModuleArchitectureTests {

  @ArchTest
  static final ArchRule BOOKING_EXCEPTIONS_MUST_REMAIN_IN_ERROR_OR_MODEL_PACKAGES =
      classes()
          .that()
          .resideInAPackage("..accommodation.booking..")
          .and()
          .haveSimpleNameEndingWith("Exception")
          .should()
          .resideInAnyPackage(
              "..accommodation.booking.exception..", "..accommodation.booking.model..");

  @ArchTest
  static final ArchRule BOOKING_EXCEPTION_HANDLERS_MUST_REMAIN_IN_ERROR_PACKAGE =
      classes()
          .that()
          .resideInAPackage("..accommodation.booking..")
          .and()
          .haveSimpleNameEndingWith("ExceptionHandler")
          .should()
          .resideInAPackage("..accommodation.booking.exception..");

  @ArchTest
  static final ArchRule BOOKING_ERROR_RESPONSES_MUST_REMAIN_IN_ERROR_PACKAGE =
      classes()
          .that()
          .resideInAPackage("..accommodation.booking..")
          .and()
          .haveSimpleNameEndingWith("ErrorResponse")
          .should()
          .resideInAPackage("..accommodation.booking.exception..");

  @ArchTest
  static final ArchRule GUESTHOUSE_MUST_NOT_DEPEND_ON_BOOKING =
      noClasses()
          .that()
          .resideInAPackage("..accommodation.guesthouse..")
          .should()
          .dependOnClassesThat()
          .resideInAPackage("..accommodation.booking..");

  @ArchTest
  static final ArchRule MODULES_MUST_BE_FREE_OF_CYCLES =
      slices().matching("com.bukovina.platform.accommodation.(*)..").should().beFreeOfCycles();
}
