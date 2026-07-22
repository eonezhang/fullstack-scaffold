package cn.tripcrm.common.spring;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.context.annotation.Bean;

import cn.tripcrm.common.spring.web.CommonReactiveExceptionHandler;

@AutoConfiguration
@ConditionalOnClass(name = "org.springframework.boot.webflux.error.ErrorWebExceptionHandler")
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.REACTIVE)
public class CommonReactiveWebConfiguration {
  /**
   * Creates the common reactive exception handler when explicitly enabled by the application.
   *
   * @return common reactive exception handler
   */
  @Bean
  @ConditionalOnProperty(prefix = "tripcrm.web.errors", name = "enabled", havingValue = "true")
  public CommonReactiveExceptionHandler commonReactiveExceptionHandler() {
    return new CommonReactiveExceptionHandler();
  }
}
