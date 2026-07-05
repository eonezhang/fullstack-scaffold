package cn.tripcrm.common.spring;

import cn.tripcrm.common.spring.web.CommonRestExceptionHandler;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration(proxyBeanMethods = false)
@Import(CommonRestExceptionHandler.class)
public class CommonSpringConfiguration {
  // Imported as a single integration hook for consuming Spring applications.
}
