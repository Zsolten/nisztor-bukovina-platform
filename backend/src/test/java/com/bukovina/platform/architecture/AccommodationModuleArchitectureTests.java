package com.bukovina.platform.architecture;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

@AnalyzeClasses(packages = "com.bukovina.platform.accommodation")
class AccommodationModuleArchitectureTests {

  @ArchTest
  static final ArchRule FEATURE_MODULES_MUST_NOT_DEPEND_ON_CATALOG =
      noClasses()
          .that()
          .resideInAnyPackage(
              "..accommodation.guesthouse..",
              "..accommodation.roomtype..",
              "..accommodation.amenity..",
              "..accommodation.pricing..",
              "..accommodation.booking..")
          .should()
          .dependOnClassesThat()
          .resideInAPackage("..accommodation.catalog..");

  @ArchTest
  static final ArchRule MODULES_MUST_BE_FREE_OF_CYCLES =
      slices().matching("com.bukovina.platform.accommodation.(*)..").should().beFreeOfCycles();
}
