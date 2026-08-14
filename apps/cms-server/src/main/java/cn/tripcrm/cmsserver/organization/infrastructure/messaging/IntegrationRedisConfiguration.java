package cn.tripcrm.cmsserver.organization.infrastructure.messaging;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
class IntegrationRedisConfiguration {

  @Bean
  IntegrationRedisClient integrationRedisClient(
      @Value("${integration.redis.host}") String host,
      @Value("${integration.redis.port}") int port,
      @Value("${integration.redis.password:}") String password,
      @Value("${integration.redis.database}") int database) {
    return new IntegrationRedisClient(host, port, password, database);
  }
}
