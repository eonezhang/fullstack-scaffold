package cn.tripcrm.authserver.infrastructure.messaging;

import io.lettuce.core.RedisBusyException;

import org.junit.jupiter.api.Test;
import org.springframework.data.redis.RedisSystemException;

import static org.assertj.core.api.Assertions.assertThat;

/** Verifies Redis consumer-group initialization error classification. */
class RedisMembershipCommandConsumerTest {

  @Test
  void recognizesBusyGroupInWrappedLettuceException() {
    RedisSystemException exception =
        new RedisSystemException(
            "Redis command failed",
            new RedisBusyException("BUSYGROUP Consumer Group name already exists"));

    assertThat(RedisMembershipCommandConsumer.isGroupAlreadyExists(exception)).isTrue();
  }

  @Test
  void recognizesBusyGroupInOuterExceptionMessage() {
    RedisSystemException exception =
        new RedisSystemException(
            "BUSYGROUP Consumer Group name already exists", new IllegalStateException());

    assertThat(RedisMembershipCommandConsumer.isGroupAlreadyExists(exception)).isTrue();
  }

  @Test
  void rejectsUnrelatedRedisFailure() {
    RedisSystemException exception =
        new RedisSystemException(
            "Redis command failed", new IllegalStateException("Connection lost"));

    assertThat(RedisMembershipCommandConsumer.isGroupAlreadyExists(exception)).isFalse();
  }
}
