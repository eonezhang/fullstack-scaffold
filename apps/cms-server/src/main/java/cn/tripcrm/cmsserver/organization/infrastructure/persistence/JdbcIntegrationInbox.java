package cn.tripcrm.cmsserver.organization.infrastructure.persistence;

import java.sql.Timestamp;

import org.springframework.jdbc.core.JdbcOperations;
import org.springframework.stereotype.Repository;

import cn.tripcrm.cmsserver.organization.domain.repository.IntegrationInbox;
import cn.tripcrm.common.id.SnowflakeIdGenerator;
import cn.tripcrm.common.integration.IntegrationEnvelope;

/** PostgreSQL inbox idempotency adapter. */
@Repository
public class JdbcIntegrationInbox implements IntegrationInbox {

  private final JdbcOperations jdbc;

  /**
   * Creates the inbox adapter.
   *
   * @param jdbc JDBC operations
   */
  public JdbcIntegrationInbox(JdbcOperations jdbc) {
    this.jdbc = jdbc;
  }

  /** {@inheritDoc} */
  @Override
  public boolean begin(IntegrationEnvelope envelope) {
    Timestamp now = Timestamp.from(envelope.occurredAt());
    return jdbc.update(
            """
            insert into integration_inbox
              (id, message_id, message_type, correlation_id, processed_at, version,
               created_at, created_by, updated_at, updated_by)
            values (?, ?, ?, ?, ?, 0, ?, 0, ?, 0)
            on conflict (message_id) do nothing
            """,
            SnowflakeIdGenerator.systemDefault().nextId(),
            envelope.messageId(),
            envelope.messageType(),
            envelope.correlationId(),
            now,
            now,
            now)
        == 1;
  }
}
