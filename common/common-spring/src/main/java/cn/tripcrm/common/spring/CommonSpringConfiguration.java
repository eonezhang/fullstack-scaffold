package cn.tripcrm.common.spring;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.context.annotation.Bean;

import cn.tripcrm.common.spring.web.CommonRestExceptionHandler;

@AutoConfiguration
public class CommonSpringConfiguration {
  /**
   * Creates the common REST exception handler when explicitly enabled by the application.
   *
   * @return common REST exception handler
   */
  @Bean
  @ConditionalOnMissingBean
  @ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
  @ConditionalOnProperty(prefix = "tripcrm.web.errors", name = "enabled", havingValue = "true")
  public CommonRestExceptionHandler commonRestExceptionHandler() {
    return new CommonRestExceptionHandler();
  }
}
