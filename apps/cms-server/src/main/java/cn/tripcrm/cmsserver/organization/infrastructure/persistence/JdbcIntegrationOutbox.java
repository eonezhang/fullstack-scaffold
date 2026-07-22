package cn.tripcrm.cmsserver.organization.infrastructure.persistence;

import java.sql.Timestamp;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcOperations;
import org.springframework.stereotype.Repository;

import cn.tripcrm.cmsserver.organization.domain.repository.IntegrationOutbox;
import cn.tripcrm.common.id.SnowflakeIdGenerator;
import cn.tripcrm.common.integration.IntegrationEnvelope;
import cn.tripcrm.common.json.JsonUtils;

/** PostgreSQL transactional outbox adapter. */
@Repository
public class JdbcIntegrationOutbox implements IntegrationOutbox {

  private static final Logger LOGGER = LoggerFactory.getLogger(JdbcIntegrationOutbox.class);

  private final JdbcOperations jdbc;

  /**
   * Creates the outbox adapter.
   *
   * @param jdbc JDBC operations
   */
  public JdbcIntegrationOutbox(JdbcOperations jdbc) {
    this.jdbc = jdbc;
  }

  /** {@inheritDoc} */
  @Override
  public void enqueue(
      IntegrationEnvelope envelope, String aggregateType, Long aggregateId, Long actorId) {
    Timestamp now = Timestamp.from(envelope.occurredAt());
    long outboxId = SnowflakeIdGenerator.systemDefault().nextId();
    jdbc.update(
        """
        insert into integration_outbox
          (id, message_id, message_type, correlation_id, aggregate_type, aggregate_id,
           payload, status, attempt_count, next_attempt_at, version,
           created_at, created_by, updated_at, updated_by)
        values (?, ?, ?, ?, ?, ?, cast(? as jsonb), 'PENDING', 0, ?, 0, ?, ?, ?, ?)
        """,
        outboxId,
        envelope.messageId(),
        envelope.messageType(),
        envelope.correlationId(),
        aggregateType,
        aggregateId,
        JsonUtils.toJson(envelope),
        now,
        now,
        actorId,
        now,
        actorId);
    if (LOGGER.isTraceEnabled()) {
      LOGGER.trace(
          "CMS integration outbox enqueued outboxId={} messageId={} messageType={} "
              + "correlationId={} aggregateType={} aggregateId={} actorId={} status=PENDING "
              + "nextAttemptAt={}",
          outboxId,
          envelope.messageId(),
          envelope.messageType(),
          envelope.correlationId(),
          aggregateType,
          aggregateId,
          actorId,
          envelope.occurredAt());
    }
  }
}
