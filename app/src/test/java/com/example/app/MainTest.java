package com.example.app;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class MainTest {
  @Test
  void readyMessageReturnsExpectedText() {
    assertThat(Main.readyMessage()).isEqualTo("Java Gradle Scaffold is ready.");
  }
}
