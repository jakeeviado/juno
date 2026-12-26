/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import org.junit.jupiter.api.Test;

/**
 * Keeps the hexagonal layering honest: dependencies only point inwards.
 *
 * <p>Packages are matched from the root ({@code org.juno.core.domain..}) because the domain also
 * has sub-packages that merely contain the words "application" or "infrastructure", such as {@code
 * domain.exception.layers.application}.
 */
class ArchitectureTest {

  private static final JavaClasses CLASSES =
      new ClassFileImporter()
          .withImportOption(new ImportOption.DoNotIncludeTests())
          .importPackages("org.juno.core");

  @Test
  void domainDoesNotDependOnApplicationOrInfrastructure() {
    noClasses()
        .that()
        .resideInAPackage("org.juno.core.domain..")
        .should()
        .dependOnClassesThat()
        .resideInAnyPackage("org.juno.core.application..", "org.juno.core.infrastructure..")
        .because("the domain is the innermost layer and must not know about the outer ones")
        .check(CLASSES);
  }

  @Test
  void applicationDoesNotDependOnInfrastructure() {
    noClasses()
        .that()
        .resideInAPackage("org.juno.core.application..")
        .should()
        .dependOnClassesThat()
        .resideInAPackage("org.juno.core.infrastructure..")
        .because("services talk to the outside world through ports, never concrete adapters")
        .check(CLASSES);
  }
}
