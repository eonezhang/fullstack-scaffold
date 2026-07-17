package com.example.app;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class MainTest {
  @Test
  void readyMessageReturnsExpectedText() {
    assertThat(Main.readyMessage()).isEqualTo("Java Gradle Scaffold is ready.");
  }
}
