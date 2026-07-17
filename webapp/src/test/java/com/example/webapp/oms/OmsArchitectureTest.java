package com.example.webapp.oms;

import com.example.webapp.WebappApplication;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

import static com.tngtech.archunit.library.Architectures.layeredArchitecture;

@AnalyzeClasses(
    packagesOf = WebappApplication.class,
    importOptions = ImportOption.DoNotIncludeTests.class)
class OmsArchitectureTest {
  @ArchTest
  static final ArchRule OMS_LAYERS_RESPECT_DDD_DEPENDENCIES =
      layeredArchitecture()
          .consideringOnlyDependenciesInLayers()
          .layer("Ui")
          .definedBy("..oms.ui..")
          .layer("Application")
          .definedBy("..oms.application..")
          .layer("Domain")
          .definedBy("..oms.domain..")
          .layer("Infrastructure")
          .definedBy("..oms.infrastructure..")
          .whereLayer("Ui")
          .mayNotBeAccessedByAnyLayer()
          .whereLayer("Application")
          .mayOnlyBeAccessedByLayers("Ui")
          .whereLayer("Domain")
          .mayOnlyBeAccessedByLayers("Application", "Infrastructure", "Ui")
          .whereLayer("Infrastructure")
          .mayNotBeAccessedByAnyLayer();
}
