package com.example.webapp;

import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import static org.assertj.core.api.Assertions.assertThat;

class WebappApplicationTest {
  @Test
  void applicationClassIsAnnotatedAsSpringBootApplication() {
    assertThat(WebappApplication.class.isAnnotationPresent(SpringBootApplication.class)).isTrue();
  }
}
