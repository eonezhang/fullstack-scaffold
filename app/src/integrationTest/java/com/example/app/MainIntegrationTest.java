package com.example.app;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class MainIntegrationTest {
  @Test
  void applicationReadyMessageIsAvailableToIntegrationLayer() {
    assertThat(Main.readyMessage()).isNotBlank().isEqualTo("Java Gradle Scaffold is ready.");
  }
}
