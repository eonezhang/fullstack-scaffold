package cn.tripcrm.cmsserver.organization.application.listener;

import java.util.Map;
import java.util.UUID;
import java.util.function.Supplier;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import cn.tripcrm.cmsserver.organization.domain.repository.IntegrationOutbox;
import cn.tripcrm.common.integration.IntegrationEnvelope;

/** Enqueues invitation membership provisioning after the acceptance transaction commits. */
@Component
public class InvitationMembershipListener {

  private static final int SCHEMA_VERSION = 1;

  private final Supplier<IntegrationOutbox> outboxSupplier;

  /**
   * Creates the invitation membership listener.
   *
   * @param outbox transactional integration outbox
   */
  public InvitationMembershipListener(IntegrationOutbox outbox) {
    this.outboxSupplier = () -> outbox;
  }

  /**
   * Enqueues membership provisioning after the invitation acceptance commits.
   *
   * @param event committed invitation acceptance event
   */
  @Async("backgroundTaskExecutor")
  @Transactional(propagation = Propagation.REQUIRES_NEW)
  @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
  public void onInvitationMembershipRequested(InvitationMembershipRequestedEvent event) {
    String messageId = UUID.randomUUID().toString();
    String correlationId = "INVITATION:" + event.invitationId() + ':' + messageId;
    IntegrationEnvelope envelope =
        new IntegrationEnvelope(
            messageId,
            "EnsureOrganizationMembership",
            SCHEMA_VERSION,
            correlationId,
            event.occurredAt(),
            Map.of(
                "organizationId", event.organizationId(),
                "userId", event.userId(),
                "role", event.role()));
    outboxSupplier.get().enqueue(envelope, "INVITATION", event.invitationId(), event.userId());
  }
}
