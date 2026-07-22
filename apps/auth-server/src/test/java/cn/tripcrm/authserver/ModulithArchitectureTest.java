package cn.tripcrm.authserver;

import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;

/** Verifies the authorization server's Spring Modulith boundaries. */
class ModulithArchitectureTest {

  @Test
  void verifiesModuleBoundaries() {
    ApplicationModules.of(AuthServerApplication.class).verify();
  }
}
