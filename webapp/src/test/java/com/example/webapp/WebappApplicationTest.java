package com.example.webapp;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.SpringBootApplication;

class WebappApplicationTest {
  @Test
  void applicationClassIsAnnotatedAsSpringBootApplication() {
    assertThat(WebappApplication.class.isAnnotationPresent(SpringBootApplication.class)).isTrue();
  }
}
