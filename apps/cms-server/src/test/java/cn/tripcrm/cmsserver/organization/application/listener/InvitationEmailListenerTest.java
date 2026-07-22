package cn.tripcrm.cmsserver.organization.application.listener;

import org.junit.jupiter.api.Test;

import cn.tripcrm.cmsserver.organization.domain.repository.EmailGateway;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

/** Verifies invitation email listener behavior. */
class InvitationEmailListenerTest {

  @Test
  void sendsInvitationEmail() {
    EmailGateway emailGateway = mock(EmailGateway.class);
    InvitationEmailListener listener = new InvitationEmailListener(emailGateway);

    listener.onInvitationEmailRequested(
        new InvitationEmailRequestedEvent(
            "member@example.com", "Example Org", "http://frontend/organization-invitations/token"));

    verify(emailGateway)
        .sendInvitation(
            "member@example.com", "Example Org", "http://frontend/organization-invitations/token");
  }
}
