package cn.tripcrm.cmsserver.organization.application.service;

import java.time.Instant;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.context.ApplicationEventPublisher;

import cn.tripcrm.cmsserver.organization.application.dto.CreateInvitationCommand;
import cn.tripcrm.cmsserver.organization.application.listener.InvitationEmailRequestedEvent;
import cn.tripcrm.cmsserver.organization.application.listener.InvitationMembershipRequestedEvent;
import cn.tripcrm.cmsserver.organization.domain.model.InvitationSnapshot;
import cn.tripcrm.cmsserver.organization.domain.model.InvitationStatus;
import cn.tripcrm.cmsserver.organization.domain.model.InvitationToken;
import cn.tripcrm.cmsserver.organization.domain.model.Organization;
import cn.tripcrm.cmsserver.organization.domain.model.OrganizationInvitation;
import cn.tripcrm.cmsserver.organization.domain.model.OrganizationRole;
import cn.tripcrm.cmsserver.organization.domain.model.OrganizationSnapshot;
import cn.tripcrm.cmsserver.organization.domain.model.OrganizationStatus;
import cn.tripcrm.cmsserver.organization.domain.repository.InvitationRepository;
import cn.tripcrm.cmsserver.organization.domain.repository.InvitationTokenGateway;
import cn.tripcrm.cmsserver.organization.domain.repository.MembershipRepository;
import cn.tripcrm.cmsserver.organization.domain.repository.OrganizationRepository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Verifies invitation application orchestration. */
class InvitationServiceTest {

  private static final Instant NOW = Instant.parse("2026-07-17T08:00:00Z");
  private static final Instant UNEXPIRED_INVITATION_TIME = Instant.parse("2099-07-17T08:00:00Z");
  private static final Long ADMIN_USER_ID = 42L;
  private static final Long ORGANIZATION_ID = 100L;
  private static final String ACCEPTANCE_LINK =
      "http://frontend/organization-invitations/raw-token";
  private static final String FRONTEND_BASE_URL = "http://frontend";
  private static final String INVITED_EMAIL = "Member@Example.com";
  private static final String ORGANIZATION_NAME = "Example Org";

  @Test
  void publishesInvitationEmailEvent() {
    OrganizationRepository organizations = mock(OrganizationRepository.class);
    InvitationRepository invitations = mock(InvitationRepository.class);
    MembershipRepository memberships = mock(MembershipRepository.class);
    InvitationTokenGateway tokens = mock(InvitationTokenGateway.class);
    ApplicationEventPublisher eventPublisher = mock(ApplicationEventPublisher.class);
    InvitationService service =
        new InvitationService(
            organizations, invitations, memberships, tokens, eventPublisher, FRONTEND_BASE_URL);
    when(organizations.findById(ORGANIZATION_ID)).thenReturn(Optional.of(approvedOrganization()));
    when(memberships.isActiveAdmin(ORGANIZATION_ID, ADMIN_USER_ID)).thenReturn(true);
    when(tokens.issue()).thenReturn(new InvitationToken("raw-token", "token-hash"));
    when(invitations.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

    service.invite(
        ORGANIZATION_ID,
        new CreateInvitationCommand(INVITED_EMAIL, OrganizationRole.MEMBER),
        ADMIN_USER_ID);

    ArgumentCaptor<Object> eventCaptor = ArgumentCaptor.forClass(Object.class);
    verify(eventPublisher).publishEvent(eventCaptor.capture());
    assertThat(eventCaptor.getValue()).isInstanceOf(InvitationEmailRequestedEvent.class);
    InvitationEmailRequestedEvent event = (InvitationEmailRequestedEvent) eventCaptor.getValue();
    assertThat(event.email()).isEqualTo(INVITED_EMAIL);
    assertThat(event.organizationName()).isEqualTo(ORGANIZATION_NAME);
    assertThat(event.acceptanceLink()).isEqualTo(ACCEPTANCE_LINK);
  }

  @Test
  void publishesMembershipEventWhenAcceptanceBegins() {
    InvitationRepository invitations = mock(InvitationRepository.class);
    MembershipRepository memberships = mock(MembershipRepository.class);
    InvitationTokenGateway tokens = mock(InvitationTokenGateway.class);
    ApplicationEventPublisher eventPublisher = mock(ApplicationEventPublisher.class);
    InvitationService service =
        new InvitationService(
            mock(OrganizationRepository.class),
            invitations,
            memberships,
            tokens,
            eventPublisher,
            FRONTEND_BASE_URL);
    OrganizationInvitation invitation = pendingInvitation();
    when(tokens.hash("raw-token")).thenReturn("token-hash");
    when(invitations.findByTokenHash("token-hash")).thenReturn(Optional.of(invitation));
    when(invitations.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

    service.accept("raw-token", 8L, "member@example.com");

    ArgumentCaptor<Object> eventCaptor = ArgumentCaptor.forClass(Object.class);
    verify(eventPublisher).publishEvent(eventCaptor.capture());
    assertThat(eventCaptor.getValue()).isInstanceOf(InvitationMembershipRequestedEvent.class);
    InvitationMembershipRequestedEvent event =
        (InvitationMembershipRequestedEvent) eventCaptor.getValue();
    assertThat(event.invitationId()).isEqualTo(2L);
    assertThat(event.organizationId()).isEqualTo(ORGANIZATION_ID);
    assertThat(event.userId()).isEqualTo(8L);
    assertThat(event.role()).isEqualTo(OrganizationRole.MEMBER.name());
  }

  private static Organization approvedOrganization() {
    return Organization.rehydrate(
        new OrganizationSnapshot(
            ORGANIZATION_ID,
            ORGANIZATION_NAME,
            "example-org",
            "owner@example.com",
            null,
            ADMIN_USER_ID,
            OrganizationStatus.APPROVED,
            null,
            null,
            0L,
            NOW,
            ADMIN_USER_ID,
            NOW,
            ADMIN_USER_ID));
  }

  private static OrganizationInvitation pendingInvitation() {
    return OrganizationInvitation.rehydrate(
        new InvitationSnapshot(
            2L,
            ORGANIZATION_ID,
            "Member@Example.com",
            "member@example.com",
            OrganizationRole.MEMBER,
            "token-hash",
            InvitationStatus.PENDING,
            UNEXPIRED_INVITATION_TIME,
            null,
            null,
            0L,
            NOW,
            ADMIN_USER_ID,
            NOW,
            ADMIN_USER_ID));
  }
}
