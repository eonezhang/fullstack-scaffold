package cn.tripcrm.common.spring;

import org.junit.jupiter.api.Test;
import org.springframework.boot.web.context.reactive.AnnotationConfigReactiveWebApplicationContext;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.core.env.MapPropertySource;

import cn.tripcrm.common.spring.web.CommonReactiveExceptionHandler;
import cn.tripcrm.common.spring.web.CommonRestExceptionHandler;

import static org.assertj.core.api.Assertions.assertThat;

class CommonSpringConfigurationTest {
  private static final String EXCEPTION_HANDLING_ENABLED = "tripcrm.web.errors.enabled=true";

  @Test
  void doesNotRegisterExceptionHandlerByDefault() {
    try (AnnotationConfigApplicationContext context = context()) {
      assertThat(context.getBeansOfType(CommonRestExceptionHandler.class)).isEmpty();
    }
  }

  @Test
  void registersExceptionHandlerWhenEnabled() {
    try (AnnotationConfigReactiveWebApplicationContext context =
        reactiveContext(EXCEPTION_HANDLING_ENABLED)) {
      assertThat(context.getBeansOfType(CommonReactiveExceptionHandler.class)).hasSize(1);
      assertThat(context.getBeansOfType(CommonRestExceptionHandler.class)).isEmpty();
    }
  }

  private AnnotationConfigApplicationContext context(String... propertyValues) {
    AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext();
    for (String propertyValue : propertyValues) {
      String[] parts = propertyValue.split("=", 2);
      context
          .getEnvironment()
          .getPropertySources()
          .addFirst(new MapPropertySource(parts[0], java.util.Map.of(parts[0], parts[1])));
    }
    context.register(CommonSpringConfiguration.class);
    context.refresh();
    return context;
  }

  private AnnotationConfigReactiveWebApplicationContext reactiveContext(String... propertyValues) {
    AnnotationConfigReactiveWebApplicationContext context =
        new AnnotationConfigReactiveWebApplicationContext();
    for (String propertyValue : propertyValues) {
      String[] parts = propertyValue.split("=", 2);
      context
          .getEnvironment()
          .getPropertySources()
          .addFirst(new MapPropertySource(parts[0], java.util.Map.of(parts[0], parts[1])));
    }
    context.register(CommonSpringConfiguration.class, CommonReactiveWebConfiguration.class);
    context.refresh();
    return context;
  }
}
