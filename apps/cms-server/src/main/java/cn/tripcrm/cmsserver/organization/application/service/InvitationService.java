package cn.tripcrm.cmsserver.organization.application.service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Collection;
import java.util.Locale;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cn.tripcrm.cmsserver.organization.application.dto.CreateInvitationCommand;
import cn.tripcrm.cmsserver.organization.application.dto.InvitationView;
import cn.tripcrm.cmsserver.organization.application.listener.InvitationEmailRequestedEvent;
import cn.tripcrm.cmsserver.organization.application.listener.InvitationMembershipRequestedEvent;
import cn.tripcrm.cmsserver.organization.domain.model.InvitationSnapshot;
import cn.tripcrm.cmsserver.organization.domain.model.InvitationStatus;
import cn.tripcrm.cmsserver.organization.domain.model.InvitationToken;
import cn.tripcrm.cmsserver.organization.domain.model.Organization;
import cn.tripcrm.cmsserver.organization.domain.model.OrganizationInvitation;
import cn.tripcrm.cmsserver.organization.domain.repository.InvitationRepository;
import cn.tripcrm.cmsserver.organization.domain.repository.InvitationTokenGateway;
import cn.tripcrm.cmsserver.organization.domain.repository.MembershipRepository;
import cn.tripcrm.cmsserver.organization.domain.repository.OrganizationRepository;
import cn.tripcrm.common.exception.ConflictException;
import cn.tripcrm.common.exception.ResourceNotFoundException;
import cn.tripcrm.common.id.SnowflakeIdGenerator;

/** Orchestrates invitation issue, query, and asynchronous acceptance. */
@Service
public class InvitationService {
  private static final Logger LOGGER = LoggerFactory.getLogger(InvitationService.class);

  private final OrganizationRepository organizations;
  private final InvitationRepository invitations;
  private final MembershipRepository memberships;
  private final InvitationTokenGateway tokens;
  private final ApplicationEventPublisher eventPublisher;
  private final String frontendBaseUrl;

  /**
   * Creates the invitation service.
   *
   * @param organizations organization persistence
   * @param invitations invitation persistence
   * @param memberships local membership projections
   * @param tokens secure token gateway
   * @param eventPublisher application event publisher
   * @param frontendBaseUrl frontend base URL
   */
  public InvitationService(
      OrganizationRepository organizations,
      InvitationRepository invitations,
      MembershipRepository memberships,
      InvitationTokenGateway tokens,
      ApplicationEventPublisher eventPublisher,
      @Value("${organization.invitation.frontend-base-url:http://localhost:3000}")
          String frontendBaseUrl) {
    this.organizations = organizations;
    this.invitations = invitations;
    this.memberships = memberships;
    this.tokens = tokens;
    this.eventPublisher = eventPublisher;
    this.frontendBaseUrl = frontendBaseUrl;
  }

  /**
   * Issues a seven-day invitation as an active organization administrator.
   *
   * @param organizationId organization identifier
   * @param command invitation form
   * @param adminUserId authenticated administrator identifier
   * @return pending invitation view
   */
  @Transactional
  public InvitationView invite(
      Long organizationId, CreateInvitationCommand command, Long adminUserId) {
    Organization organization = requireOrganization(organizationId);
    requireAdmin(organization, adminUserId);
    Instant now = Instant.now();
    InvitationToken token = tokens.issue();
    String normalizedEmail = command.email().trim().toLowerCase(Locale.ROOT);
    OrganizationInvitation invitation =
        OrganizationInvitation.issue(
            new InvitationSnapshot(
                SnowflakeIdGenerator.systemDefault().nextId(),
                organizationId,
                command.email().trim(),
                normalizedEmail,
                command.role(),
                token.tokenHash(),
                InvitationStatus.PENDING,
                now.plus(7, ChronoUnit.DAYS),
                null,
                null,
                0L,
                now,
                adminUserId,
                now,
                adminUserId));
    OrganizationInvitation saved = invitations.save(invitation);
    var event =
        new InvitationEmailRequestedEvent(
            command.email().trim(),
            organization.snapshot().name(),
            frontendBaseUrl + "/organization-invitations/" + token.rawToken());
    eventPublisher.publishEvent(event);
    if (LOGGER.isInfoEnabled()) {
      LOGGER.info("Invitation email event successfully: {}", event.acceptanceLink());
    }

    return InvitationView.from(saved.snapshot());
  }

  /**
   * Lists invitations as an active organization administrator.
   *
   * @param organizationId organization identifier
   * @param adminUserId authenticated administrator identifier
   * @return invitation views
   */
  @Transactional(readOnly = true)
  public Collection<InvitationView> list(Long organizationId, Long adminUserId) {
    requireAdmin(requireOrganization(organizationId), adminUserId);
    return invitations.findAllByOrganizationId(organizationId).stream()
        .map(OrganizationInvitation::snapshot)
        .map(InvitationView::from)
        .toList();
  }

  /**
   * Begins invitation acceptance for the matching JWT identity.
   *
   * @param rawToken presented secret token
   * @param userId authenticated user identifier
   * @param email authenticated user email
   * @return accepting invitation view
   */
  @Transactional
  public InvitationView accept(String rawToken, Long userId, String email) {
    OrganizationInvitation invitation =
        invitations
            .findByTokenHash(tokens.hash(rawToken))
            .orElseThrow(() -> new ResourceNotFoundException("Invitation", 0L));
    Instant now = Instant.now();
    invitation.beginAcceptance(userId, email, now);
    OrganizationInvitation saved = invitations.save(invitation);
    InvitationSnapshot snapshot = saved.snapshot();
    eventPublisher.publishEvent(
        new InvitationMembershipRequestedEvent(
            snapshot.id(), snapshot.organizationId(), userId, snapshot.role().name(), now));
    return InvitationView.from(snapshot);
  }

  private Organization requireOrganization(Long organizationId) {
    return organizations
        .findById(organizationId)
        .orElseThrow(() -> new ResourceNotFoundException("Organization", organizationId));
  }

  private void requireAdmin(Organization organization, Long userId) {
    if (!organization.isApproved()
        || !memberships.isActiveAdmin(organization.snapshot().id(), userId)) {
      throw new ConflictException("An active organization ADMIN membership is required.");
    }
  }
}
