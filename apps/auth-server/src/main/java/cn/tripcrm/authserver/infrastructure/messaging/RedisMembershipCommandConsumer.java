package cn.tripcrm.authserver.infrastructure.messaging;

import java.time.Duration;
import java.util.List;
import java.util.Map;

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
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import cn.tripcrm.authserver.application.service.MembershipCommandService;
import cn.tripcrm.authserver.domain.model.MembershipRequest;
import cn.tripcrm.authserver.domain.model.OrganizationRole;
import cn.tripcrm.common.integration.IntegrationEnvelope;
import cn.tripcrm.common.json.JsonUtils;

/** Redis Streams inbound adapter for membership commands. */
@Component
public class RedisMembershipCommandConsumer {

  private static final Logger LOGGER =
      LoggerFactory.getLogger(RedisMembershipCommandConsumer.class);

  private final StringRedisTemplate redis;
  private final MembershipCommandService service;
  private final String stream;
  private final String group;
  private final String consumerName;

  /**
   * Creates the Redis command consumer.
   *
   * @param redis Redis template
   * @param service membership use case
   * @param stream command stream name
   * @param group command consumer group
   * @param consumerName unique consumer name
   */
  public RedisMembershipCommandConsumer(
      StringRedisTemplate redis,
      MembershipCommandService service,
      @Value("${integration.redis.cms-command-stream:tripcrm:cms:membership-commands}")
          String stream,
      @Value("${integration.redis.auth-command-group:auth-membership-workers}") String group,
      @Value("${integration.redis.consumer-name:${spring.application.name}}") String consumerName) {
    this.redis = redis;
    this.service = service;
    this.stream = stream;
    this.group = group;
    this.consumerName = consumerName;
  }

  /** Polls and acknowledges a bounded batch of commands. */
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
    if (records != null && !records.isEmpty()) {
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
      if (isGroupAlreadyExists(exception)) {
        return true;
      }
      if (LOGGER.isErrorEnabled()) {
        LOGGER.error(
            "Failed to ensure Redis consumer group stream={} group={}", stream, group, exception);
      }
      return false;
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
      Object serialized = record.getValue().get("envelope");
      IntegrationEnvelope envelope =
          JsonUtils.fromJson(String.valueOf(serialized), IntegrationEnvelope.class);
      validate(envelope);
      Map<String, Object> payload = envelope.payload();
      Long organizationId = number(payload, "organizationId");
      Long userId = number(payload, "userId");
      OrganizationRole role = OrganizationRole.valueOf(String.valueOf(payload.get("role")));
      if (LOGGER.isTraceEnabled()) {
        LOGGER.trace(
            "Auth membership command received redisRecordId={} stream={} group={} messageId={} "
                + "correlationId={} organizationId={} userId={} role={}",
            record.getId(),
            stream,
            group,
            envelope.messageId(),
            envelope.correlationId(),
            organizationId,
            userId,
            role);
      }
      service.ensureMembership(
          new MembershipRequest(
              envelope.messageId(), envelope.correlationId(), organizationId, userId, role));
      redis.opsForStream().acknowledge(stream, group, record.getId());
      if (LOGGER.isTraceEnabled()) {
        LOGGER.trace(
            "Auth membership command acknowledged redisRecordId={} stream={} group={} "
                + "messageId={} correlationId={} organizationId={} userId={} role={}",
            record.getId(),
            stream,
            group,
            envelope.messageId(),
            envelope.correlationId(),
            organizationId,
            userId,
            role);
      }
    } catch (RuntimeException exception) {
      if (LOGGER.isWarnEnabled()) {
        LOGGER.warn("Membership command {} will be retried", record.getId(), exception);
      }
    }
  }

  private static void validate(IntegrationEnvelope envelope) {
    if (!"EnsureOrganizationMembership".equals(envelope.messageType())
        || envelope.schemaVersion() != 1) {
      throw new IllegalArgumentException("Unsupported membership command envelope.");
    }
  }

  private static Long number(Map<String, Object> payload, String key) {
    Object value = payload.get(key);
    if (!(value instanceof Number number)) {
      throw new IllegalArgumentException("Missing numeric payload field: " + key);
    }
    return number.longValue();
  }
}
