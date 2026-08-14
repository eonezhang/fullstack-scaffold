package cn.tripcrm.cmsserver.organization.infrastructure.messaging;

import java.time.Duration;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Range;
import org.springframework.data.redis.RedisSystemException;
import org.springframework.data.redis.connection.stream.Consumer;
import org.springframework.data.redis.connection.stream.MapRecord;
import org.springframework.data.redis.connection.stream.PendingMessages;
import org.springframework.data.redis.connection.stream.ReadOffset;
import org.springframework.data.redis.connection.stream.RecordId;
import org.springframework.data.redis.connection.stream.StreamOffset;
import org.springframework.data.redis.connection.stream.StreamReadOptions;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import cn.tripcrm.cmsserver.organization.application.service.MembershipResultService;
import cn.tripcrm.common.integration.IntegrationEnvelope;
import cn.tripcrm.common.json.JsonUtils;

/** Redis Streams inbound adapter for authoritative membership results. */
@Component
public class RedisMembershipResultConsumer {

  private static final Logger LOGGER = LoggerFactory.getLogger(RedisMembershipResultConsumer.class);

  private final IntegrationRedisClient redis;
  private final MembershipResultService service;
  private final String stream;
  private final String group;
  private final String consumerName;

  /**
   * Creates the result consumer.
   *
   * @param redis Redis template
   * @param service membership result use case
   * @param stream auth result stream
   * @param group CMS consumer group
   * @param consumerName unique consumer name
   */
  public RedisMembershipResultConsumer(
      IntegrationRedisClient redis,
      MembershipResultService service,
      @Value("${integration.redis.auth-result-stream:tripcrm:auth:membership-results}")
          String stream,
      @Value("${integration.redis.cms-result-group:cms-membership-workers}") String group,
      @Value("${integration.redis.consumer-name:${spring.application.name}}") String consumerName) {
    this.redis = redis;
    this.service = service;
    this.stream = stream;
    this.group = group;
    this.consumerName = consumerName;
  }

  /** Polls and acknowledges a bounded batch of membership results. */
  @SuppressWarnings("unchecked")
  @Scheduled(fixedDelayString = "${integration.redis.poll-delay:500}")
  public void consume() {
    if (!ensureGroup()) {
      return;
    }
    reclaimStale();
    List<MapRecord<String, Object, Object>> records =
        redis
            .opsForStream()
            .read(
                Consumer.from(group, consumerName),
                StreamReadOptions.empty().count(20).block(Duration.ofMillis(100)),
                StreamOffset.create(stream, ReadOffset.lastConsumed()));
    if (records != null) {
      records.forEach(this::process);
    }
  }

  private void reclaimStale() {
    PendingMessages pending =
        redis.opsForStream().pending(stream, group, Range.unbounded(), 20, Duration.ofSeconds(30));
    if (pending.isEmpty()) {
      return;
    }
    RecordId[] ids = pending.stream().map(message -> message.getId()).toArray(RecordId[]::new);
    List<MapRecord<String, Object, Object>> reclaimed =
        redis.opsForStream().claim(stream, group, consumerName, Duration.ofSeconds(30), ids);
    reclaimed.forEach(this::process);
  }

  private boolean ensureGroup() {
    try {
      redis.opsForStream().createGroup(stream, ReadOffset.from("0-0"), group);
      return true;
    } catch (RedisSystemException exception) {
      return isGroupAlreadyExists(exception);
    }
  }

  static boolean isGroupAlreadyExists(Throwable exception) {
    Throwable cause = exception;
    while (cause != null) {
      String message = cause.getMessage();
      if (message != null && message.contains("BUSYGROUP")) {
        return true;
      }
      cause = cause.getCause();
    }
    return false;
  }

  private void process(MapRecord<String, Object, Object> record) {
    try {
      IntegrationEnvelope envelope =
          JsonUtils.fromJson(
              String.valueOf(record.getValue().get("envelope")), IntegrationEnvelope.class);
      if (LOGGER.isTraceEnabled()) {
        LOGGER.trace(
            "CMS membership result received redisRecordId={} stream={} group={} messageId={} "
                + "messageType={} correlationId={} payload={}",
            record.getId(),
            stream,
            group,
            envelope.messageId(),
            envelope.messageType(),
            envelope.correlationId(),
            envelope.payload());
      }
      service.apply(envelope);
      redis.opsForStream().acknowledge(stream, group, record.getId());
      if (LOGGER.isTraceEnabled()) {
        LOGGER.trace(
            "CMS membership result acknowledged redisRecordId={} stream={} group={} messageId={} "
                + "correlationId={}",
            record.getId(),
            stream,
            group,
            envelope.messageId(),
            envelope.correlationId());
      }
    } catch (RuntimeException exception) {
      if (LOGGER.isWarnEnabled()) {
        LOGGER.warn("Membership result {} will be retried", record.getId(), exception);
      }
    }
  }
}
