package cn.tripcrm.cmsserver.organization.infrastructure.messaging;

import org.springframework.beans.factory.DisposableBean;
import org.springframework.data.redis.connection.RedisPassword;
import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.core.StreamOperations;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.util.StringUtils;

final class IntegrationRedisClient implements DisposableBean {

  private final LettuceConnectionFactory connectionFactory;
  private final StringRedisTemplate redis;

  IntegrationRedisClient(String host, int port, String password, int database) {
    RedisStandaloneConfiguration configuration = new RedisStandaloneConfiguration();
    configuration.setHostName(host);
    configuration.setPort(port);
    configuration.setDatabase(database);
    if (StringUtils.hasText(password)) {
      configuration.setPassword(RedisPassword.of(password));
    }
    connectionFactory = new LettuceConnectionFactory(configuration);
    connectionFactory.afterPropertiesSet();
    redis = new StringRedisTemplate(connectionFactory);
  }

  StreamOperations<String, Object, Object> opsForStream() {
    return redis.opsForStream();
  }

  @Override
  public void destroy() {
    connectionFactory.destroy();
  }
}
