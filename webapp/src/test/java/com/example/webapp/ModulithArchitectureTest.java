package com.example.webapp;

import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;

class ModulithArchitectureTest {
  @Test
  void verifiesApplicationModules() {
    ApplicationModules.of(WebappApplication.class).verify();
  }
}
