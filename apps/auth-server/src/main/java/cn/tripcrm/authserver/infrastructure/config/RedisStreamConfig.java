package cn.tripcrm.authserver.infrastructure.config;

import java.time.Duration;
import java.util.concurrent.Executors;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.RedisSystemException;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.connection.RedisPassword;
import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.connection.stream.Consumer;
import org.springframework.data.redis.connection.stream.ReadOffset;
import org.springframework.data.redis.connection.stream.StreamOffset;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.data.redis.stream.StreamMessageListenerContainer;
import org.springframework.data.redis.stream.Subscription;

import cn.tripcrm.authserver.infrastructure.messaging.OrganizationApproveEventStreamConsumer;
import cn.tripcrm.domain.event.OrgnizationApprovedEvent;

@Configuration(proxyBeanMethods = false)
public class RedisStreamConfig {
  // 读取 spring.redis-stream 配置段
  @Bean(name = "streamRedisProperties")
  @ConfigurationProperties(prefix = "spring.redis-stream")
  public StreamRedisProperties streamRedisProperties() {
    return new StreamRedisProperties();
  }

  // 创建 Stream 专用的 ConnectionFactory，并标记为 @Primary
  @Bean(name = "streamConnectionFactory")
  public LettuceConnectionFactory streamConnectionFactory(
      @Qualifier("streamRedisProperties") StreamRedisProperties streamRedisProperties) {
    var config = new RedisStandaloneConfiguration();
    config.setHostName(streamRedisProperties.getHost());
    config.setPort(streamRedisProperties.getPort());
    if (streamRedisProperties.getPassword() != null
        && !streamRedisProperties.getPassword().isBlank()) {
      config.setPassword(RedisPassword.of(streamRedisProperties.getPassword()));
    }
    config.setDatabase(streamRedisProperties.getDatabase());
    return new LettuceConnectionFactory(config);
  }

  // 基于 Primary ConnectionFactory 自动注入创建的主 RedisTemplate
  @Bean(name = "streamStringRedisTemplate")
  public StringRedisTemplate streamStringRedisTemplate(
      @Qualifier("streamConnectionFactory") RedisConnectionFactory streamConnectionFactory) {
    return new StringRedisTemplate(streamConnectionFactory);
  }

  /** 声明 Lua 脚本：原子化完成死信队列 XADD 和原队列 XACK */
  @Bean
  public DefaultRedisScript<Long> moveToDlqScript() {
    String script =
        """
        local dlqId = redis.call('XADD', KEYS[2], '*', 'payload', ARGV[3]);
        if dlqId then
            redis.call('XACK', KEYS[1], ARGV[1], ARGV[2]);
            return 1;
        else
            return 0;
        end;
        """;

    DefaultRedisScript<Long> redisScript = new DefaultRedisScript<>();
    redisScript.setScriptText(script);
    redisScript.setResultType(Long.class);
    return redisScript;
  }

  @Bean
  public Subscription streamSubscription(
      @Qualifier("streamConnectionFactory") RedisConnectionFactory connectionFactory,
      @Qualifier("streamStringRedisTemplate") StringRedisTemplate redisTemplate,
      OrganizationApproveEventStreamConsumer consumer) {

    initConsumerGroup(redisTemplate);

    // 使用 Java 25 虚拟线程 Executor 驱动 Stream 轮询
    var options =
        StreamMessageListenerContainer.StreamMessageListenerContainerOptions.builder()
            .pollTimeout(Duration.ofSeconds(2))
            .batchSize(10)
            .executor(Executors.newVirtualThreadPerTaskExecutor()) // 启用 Virtual Threads
            .build();

    var container = StreamMessageListenerContainer.create(connectionFactory, options);

    // 手动 ACK 模式 + 监听 lastConsumed ('>') 保持 ReadOffset 自动恢复
    Subscription subscription =
        container.receive(
            Consumer.from(OrgnizationApprovedEvent.GROUP_NAME, "consumer-vthread-1"),
            StreamOffset.create(OrgnizationApprovedEvent.STREAM_KEY, ReadOffset.lastConsumed()),
            consumer);

    container.start();
    return subscription;
  }

  private void initConsumerGroup(StringRedisTemplate redisTemplate) {
    try {
      redisTemplate
          .opsForStream()
          .createGroup(
              OrgnizationApprovedEvent.STREAM_KEY,
              ReadOffset.from("0"),
              OrgnizationApprovedEvent.GROUP_NAME);
    } catch (RedisSystemException ignored) {
      // 组存在时忽略
    }
  }

  static final class StreamRedisProperties {
    private String host;
    private int port;
    private String password;
    private int database;

    public String getHost() {
      return host;
    }

    public void setHost(String host) {
      this.host = host;
    }

    public int getPort() {
      return port;
    }

    public void setPort(int port) {
      this.port = port;
    }

    public String getPassword() {
      return password;
    }

    public void setPassword(String password) {
      this.password = password;
    }

    public int getDatabase() {
      return database;
    }

    public void setDatabase(int database) {
      this.database = database;
    }
  }
}
