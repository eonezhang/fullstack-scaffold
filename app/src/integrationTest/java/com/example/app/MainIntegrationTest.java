package com.example.app;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class MainIntegrationTest {
  @Test
  void applicationReadyMessageIsAvailableToIntegrationLayer() {
    assertThat(Main.readyMessage()).isNotBlank().isEqualTo("Java Gradle Scaffold is ready.");
  }
}
