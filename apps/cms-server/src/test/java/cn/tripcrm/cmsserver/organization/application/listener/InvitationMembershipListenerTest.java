package cn.tripcrm.cmsserver.organization.application.listener;

import java.time.Instant;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import cn.tripcrm.cmsserver.organization.domain.repository.IntegrationOutbox;
import cn.tripcrm.common.integration.IntegrationEnvelope;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

/** Verifies invitation membership listener behavior. */
class InvitationMembershipListenerTest {

  private static final Instant NOW = Instant.parse("2026-07-17T08:00:00Z");

  @Test
  void enqueuesMembershipProvisioning() {
    IntegrationOutbox outbox = mock(IntegrationOutbox.class);
    InvitationMembershipListener listener = new InvitationMembershipListener(outbox);

    listener.onInvitationMembershipRequested(
        new InvitationMembershipRequestedEvent(2L, 100L, 8L, "MEMBER", NOW));

    ArgumentCaptor<IntegrationEnvelope> envelopeCaptor =
        ArgumentCaptor.forClass(IntegrationEnvelope.class);
    verify(outbox).enqueue(envelopeCaptor.capture(), eq("INVITATION"), eq(2L), eq(8L));
    IntegrationEnvelope envelope = envelopeCaptor.getValue();
    assertThat(envelope.messageType()).isEqualTo("EnsureOrganizationMembership");
    assertThat(envelope.occurredAt()).isEqualTo(NOW);
    assertThat(envelope.correlationId()).startsWith("INVITATION:2:");
    assertThat(envelope.payload())
        .containsEntry("organizationId", 100L)
        .containsEntry("userId", 8L)
        .containsEntry("role", "MEMBER");
  }
}
