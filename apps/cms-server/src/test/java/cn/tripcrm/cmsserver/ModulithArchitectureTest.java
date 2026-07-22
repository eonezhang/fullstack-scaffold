package cn.tripcrm.cmsserver;

import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;

/** Verifies CMS bounded-context module boundaries. */
class ModulithArchitectureTest {

  @Test
  void verifiesModuleBoundaries() {
    ApplicationModules.of(CmsServerApplication.class).verify();
  }
}
