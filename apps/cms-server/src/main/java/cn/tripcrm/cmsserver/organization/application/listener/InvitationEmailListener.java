package cn.tripcrm.cmsserver.organization.application.listener;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import cn.tripcrm.cmsserver.organization.domain.repository.EmailGateway;

/** Sends invitation emails only after the surrounding transaction commits. */
@Component
public class InvitationEmailListener {

  private static final Logger LOGGER = LoggerFactory.getLogger(InvitationEmailListener.class);

  private final EmailGateway emailGateway;

  /**
   * Creates the invitation email listener.
   *
   * @param emailGateway invitation email gateway
   */
  public InvitationEmailListener(EmailGateway emailGateway) {
    this.emailGateway = emailGateway;
  }

  /**
   * Sends the invitation email after the invitation transaction commits.
   *
   * @param event committed invitation email event
   */
  @Async("backgroundTaskExecutor")
  @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
  public void onInvitationEmailRequested(InvitationEmailRequestedEvent event) {
    try {
      emailGateway.sendInvitation(event.email(), event.organizationName(), event.acceptanceLink());
    } catch (RuntimeException ex) {
      if (LOGGER.isWarnEnabled()) {
        LOGGER.warn("Failed to send invitation email to {} after commit.", event.email(), ex);
      }
    }
  }
}
