package cn.tripcrm.authserver.infrastructure.messaging;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.connection.stream.StreamRecords;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.jdbc.core.JdbcOperations;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/** Publishes committed auth membership results with bounded exponential retry delays. */
@Component
public class RedisResultOutboxPublisher {

  private static final Logger LOGGER = LoggerFactory.getLogger(RedisResultOutboxPublisher.class);
  private static final long MAX_BACKOFF_SECONDS = 300L;
  private static final String MARK_PUBLISHED_SQL =
      """
      update integration_outbox
      set status = 'PUBLISHED', published_at = now(), updated_at = now(), version = version + 1
      where id = ? and status = 'PENDING'
      """;
  private static final String DELAY_RETRY_SQL =
      """
      update integration_outbox
      set attempt_count = ?, next_attempt_at = ?, updated_at = now(), version = version + 1
      where id = ? and status = 'PENDING'
      """;

  private final JdbcOperations jdbc;
  private final StringRedisTemplate redis;
  private final String resultStream;

  /**
   * Creates the auth result publisher.
   *
   * @param jdbc outbox persistence
   * @param redis Redis template
   * @param resultStream CMS result stream
   */
  public RedisResultOutboxPublisher(
      JdbcOperations jdbc,
      StringRedisTemplate redis,
      @Value("${integration.redis.auth-result-stream:tripcrm:auth:membership-results}")
          String resultStream) {
    this.jdbc = jdbc;
    this.redis = redis;
    this.resultStream = resultStream;
  }

  /** Publishes a bounded batch of due outbox messages. */
  @Scheduled(fixedDelayString = "${integration.redis.outbox-delay:500}")
  public void publish() {
    List<OutboxRow> rows =
        jdbc.query(
            """
            select id, message_id, message_type, correlation_id, payload::text, attempt_count
            from integration_outbox
            where status = 'PENDING' and next_attempt_at <= now()
            order by created_at
            limit 20
            """,
            (resultSet, ignored) -> mapRow(resultSet));
    rows.forEach(this::publishOne);
  }

  private void publishOne(OutboxRow row) {
    try {
      if (LOGGER.isTraceEnabled()) {
        LOGGER.trace(
            "Auth outbox publishing result outboxId={} messageId={} messageType={} "
                + "correlationId={} stream={} attemptCount={} payload={}",
            row.id(),
            row.messageId(),
            row.messageType(),
            row.correlationId(),
            resultStream,
            row.attemptCount(),
            row.payload());
      }
      redis
          .opsForStream()
          .add(
              StreamRecords.newRecord()
                  .ofMap(Map.of("envelope", row.payload()))
                  .withStreamKey(resultStream));
      jdbc.update(MARK_PUBLISHED_SQL, row.id());
      if (LOGGER.isTraceEnabled()) {
        LOGGER.trace(
            "Auth outbox published result outboxId={} messageId={} correlationId={} "
                + "stream={} status=PUBLISHED",
            row.id(),
            row.messageId(),
            row.correlationId(),
            resultStream);
      }
    } catch (RuntimeException exception) {
      int attempts = row.attemptCount() + 1;
      long delay = Math.min(1L << Math.min(attempts, 8), MAX_BACKOFF_SECONDS);
      Instant nextAttempt = Instant.now().plus(delay, ChronoUnit.SECONDS);
      jdbc.update(DELAY_RETRY_SQL, attempts, Timestamp.from(nextAttempt), row.id());
      if (LOGGER.isTraceEnabled()) {
        LOGGER.trace(
            "Auth outbox delayed result outboxId={} messageId={} correlationId={} "
                + "attemptCount={} nextAttemptAt={}",
            row.id(),
            row.messageId(),
            row.correlationId(),
            attempts,
            nextAttempt);
      }
      if (LOGGER.isWarnEnabled()) {
        LOGGER.warn(
            "Auth outbox message {} delayed after publication failure", row.id(), exception);
      }
    }
  }

  private static OutboxRow mapRow(ResultSet resultSet) throws SQLException {
    return new OutboxRow(
        resultSet.getLong("id"),
        resultSet.getString("message_id"),
        resultSet.getString("message_type"),
        resultSet.getString("correlation_id"),
        resultSet.getString("payload"),
        resultSet.getInt("attempt_count"));
  }

  private record OutboxRow(
      long id,
      String messageId,
      String messageType,
      String correlationId,
      String payload,
      int attemptCount) {}
}
