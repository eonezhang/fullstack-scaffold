package cn.tripcrm.authserver.infrastructure.persistence;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcOperations;
import org.springframework.stereotype.Repository;

import cn.tripcrm.authserver.domain.model.MembershipRequest;
import cn.tripcrm.authserver.domain.model.MembershipResult;
import cn.tripcrm.authserver.domain.repository.MembershipSagaRepository;
import cn.tripcrm.authserver.infrastructure.persistence.entity.OrganizationMembershipPO;
import cn.tripcrm.authserver.infrastructure.persistence.entity.UserAccountPO;
import cn.tripcrm.authserver.infrastructure.persistence.jpa.OrganizationMembershipJpaRepository;
import cn.tripcrm.authserver.infrastructure.persistence.jpa.UserAccountJpaRepository;
import cn.tripcrm.common.id.SnowflakeIdGenerator;
import cn.tripcrm.common.integration.IntegrationEnvelope;
import cn.tripcrm.common.json.JsonUtils;

/** JPA/JDBC adapter atomically persisting auth-side saga state. */
@Repository
public class JpaMembershipSagaRepository implements MembershipSagaRepository {

  private static final Logger LOGGER = LoggerFactory.getLogger(JpaMembershipSagaRepository.class);
  private static final int SCHEMA_VERSION = 1;

  private final UserAccountJpaRepository users;
  private final OrganizationMembershipJpaRepository memberships;
  private final JdbcOperations jdbc;

  /**
   * Creates the saga repository.
   *
   * @param users user persistence
   * @param memberships authoritative memberships
   * @param jdbc integration ledger persistence
   */
  public JpaMembershipSagaRepository(
      UserAccountJpaRepository users,
      OrganizationMembershipJpaRepository memberships,
      JdbcOperations jdbc) {
    this.users = users;
    this.memberships = memberships;
    this.jdbc = jdbc;
  }

  /** {@inheritDoc} */
  @Override
  public MembershipResult process(MembershipRequest request) {
    Instant now = Instant.now();
    long inboxId = SnowflakeIdGenerator.systemDefault().nextId();
    int inserted =
        jdbc.update(
            """
            insert into integration_inbox
              (id, message_id, message_type, correlation_id, processed_at, version,
               created_at, created_by, updated_at, updated_by)
            values (?, ?, 'EnsureOrganizationMembership', ?, ?, 0, ?, 0, ?, 0)
            on conflict (message_id) do nothing
            """,
            inboxId,
            request.messageId(),
            request.correlationId(),
            Timestamp.from(now),
            Timestamp.from(now),
            Timestamp.from(now));
    if (inserted == 0) {
      if (LOGGER.isTraceEnabled()) {
        LOGGER.trace(
            "Auth membership saga skipped duplicate command messageId={} correlationId={} "
                + "organizationId={} userId={} role={}",
            request.messageId(),
            request.correlationId(),
            request.organizationId(),
            request.userId(),
            request.role());
      }
      return new MembershipResult(
          request.correlationId(),
          request.organizationId(),
          request.userId(),
          request.role(),
          true,
          null,
          true);
    }
    MembershipResult result = ensureForEnabledUser(request);
    if (LOGGER.isTraceEnabled()) {
      LOGGER.trace(
          "Auth membership saga ensured organizationId={} userId={} role={} success={} "
              + "errorCode={} messageId={} correlationId={}",
          result.organizationId(),
          result.userId(),
          result.role(),
          result.success(),
          result.errorCode(),
          request.messageId(),
          result.correlationId());
    }
    enqueueResult(result, now);
    return result;
  }

  private MembershipResult ensureForEnabledUser(MembershipRequest request) {
    UserAccountPO user = users.findById(request.userId()).orElse(null);
    if (user == null) {
      if (LOGGER.isTraceEnabled()) {
        LOGGER.trace(
            "Auth membership saga user missing organizationId={} userId={} role={} "
                + "messageId={} correlationId={}",
            request.organizationId(),
            request.userId(),
            request.role(),
            request.messageId(),
            request.correlationId());
      }
      return failure(request, "USER_NOT_FOUND");
    }
    if (!user.isEnabled()) {
      if (LOGGER.isTraceEnabled()) {
        LOGGER.trace(
            "Auth membership saga user disabled organizationId={} userId={} role={} "
                + "messageId={} correlationId={}",
            request.organizationId(),
            request.userId(),
            request.role(),
            request.messageId(),
            request.correlationId());
      }
      return failure(request, "USER_DISABLED");
    }
    OrganizationMembershipPO membership =
        memberships
            .findByOrganizationIdAndUserId(request.organizationId(), request.userId())
            .orElseGet(
                () ->
                    OrganizationMembershipPO.create(
                        SnowflakeIdGenerator.systemDefault().nextId(),
                        request.organizationId(),
                        request.userId(),
                        request.role()));
    membership.ensureRole(request.role());
    OrganizationMembershipPO saved = memberships.save(membership);
    return new MembershipResult(
        request.correlationId(),
        request.organizationId(),
        request.userId(),
        saved.getRole(),
        true,
        null,
        false);
  }

  private static MembershipResult failure(MembershipRequest request, String errorCode) {
    return new MembershipResult(
        request.correlationId(),
        request.organizationId(),
        request.userId(),
        request.role(),
        false,
        errorCode,
        false);
  }

  private void enqueueResult(MembershipResult result, Instant now) {
    String resultMessageId = UUID.randomUUID().toString();
    String messageType =
        result.success() ? "OrganizationMembershipEnsured" : "OrganizationMembershipRejected";
    IntegrationEnvelope envelope =
        new IntegrationEnvelope(
            resultMessageId,
            messageType,
            SCHEMA_VERSION,
            result.correlationId(),
            now,
            Map.of(
                "organizationId", result.organizationId(),
                "userId", result.userId(),
                "role", result.role().name(),
                "success", result.success(),
                "errorCode", result.errorCode() == null ? "" : result.errorCode()));
    jdbc.update(
        """
        insert into integration_outbox
          (id, message_id, message_type, correlation_id, payload, status, attempt_count,
           next_attempt_at, version, created_at, created_by, updated_at, updated_by)
        values (?, ?, ?, ?, cast(? as jsonb), 'PENDING', 0, ?, 0, ?, 0, ?, 0)
        """,
        SnowflakeIdGenerator.systemDefault().nextId(),
        resultMessageId,
        messageType,
        result.correlationId(),
        JsonUtils.toJson(envelope),
        Timestamp.from(now),
        Timestamp.from(now),
        Timestamp.from(now));
    if (LOGGER.isTraceEnabled()) {
      LOGGER.trace(
          "Auth membership result enqueued messageId={} messageType={} correlationId={} "
              + "organizationId={} userId={} role={} success={} errorCode={} status=PENDING",
          resultMessageId,
          messageType,
          result.correlationId(),
          result.organizationId(),
          result.userId(),
          result.role(),
          result.success(),
          result.errorCode());
    }
  }
}
