package cn.tripcrm.cmsserver.organization.application.service;

import java.time.Instant;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cn.tripcrm.cmsserver.organization.domain.model.InvitationSnapshot;
import cn.tripcrm.cmsserver.organization.domain.model.InvitationStatus;
import cn.tripcrm.cmsserver.organization.domain.model.MembershipSnapshot;
import cn.tripcrm.cmsserver.organization.domain.model.Organization;
import cn.tripcrm.cmsserver.organization.domain.model.OrganizationInvitation;
import cn.tripcrm.cmsserver.organization.domain.model.OrganizationMembership;
import cn.tripcrm.cmsserver.organization.domain.model.OrganizationRole;
import cn.tripcrm.cmsserver.organization.domain.model.OrganizationStatus;
import cn.tripcrm.cmsserver.organization.domain.repository.IntegrationInbox;
import cn.tripcrm.cmsserver.organization.domain.repository.InvitationRepository;
import cn.tripcrm.cmsserver.organization.domain.repository.MembershipRepository;
import cn.tripcrm.cmsserver.organization.domain.repository.OrganizationRepository;
import cn.tripcrm.common.exception.ResourceNotFoundException;
import cn.tripcrm.common.id.SnowflakeIdGenerator;
import cn.tripcrm.common.integration.IntegrationEnvelope;

/** Applies idempotent auth membership results to CMS saga aggregates and projections. */
@Service
public class MembershipResultService {

  private static final Logger LOGGER = LoggerFactory.getLogger(MembershipResultService.class);
  private static final int CORRELATION_PART_COUNT = 3;
  private static final String ORGANIZATION_SAGA = "ORGANIZATION";
  private static final String INVITATION_SAGA = "INVITATION";

  private final IntegrationInbox inbox;
  private final OrganizationRepository organizations;
  private final InvitationRepository invitations;
  private final MembershipRepository memberships;

  /**
   * Creates the result service.
   *
   * @param inbox integration idempotency ledger
   * @param organizations organization persistence
   * @param invitations invitation persistence
   * @param memberships membership projection persistence
   */
  public MembershipResultService(
      IntegrationInbox inbox,
      OrganizationRepository organizations,
      InvitationRepository invitations,
      MembershipRepository memberships) {
    this.inbox = inbox;
    this.organizations = organizations;
    this.invitations = invitations;
    this.memberships = memberships;
  }

  /**
   * Applies one versioned result atomically and harmlessly ignores duplicate delivery.
   *
   * @param envelope auth membership result
   */
  @Transactional
  public void apply(IntegrationEnvelope envelope) {
    validate(envelope);
    if (LOGGER.isTraceEnabled()) {
      LOGGER.trace(
          "CMS membership result applying messageId={} messageType={} correlationId={} payload={}",
          envelope.messageId(),
          envelope.messageType(),
          envelope.correlationId(),
          envelope.payload());
    }
    if (!inbox.begin(envelope)) {
      if (LOGGER.isTraceEnabled()) {
        LOGGER.trace(
            "CMS membership result skipped duplicate messageId={} messageType={} correlationId={}",
            envelope.messageId(),
            envelope.messageType(),
            envelope.correlationId());
      }
      return;
    }
    String[] correlation = envelope.correlationId().split(":", 3);
    if (correlation.length != CORRELATION_PART_COUNT) {
      throw new IllegalArgumentException("Invalid membership result correlation.");
    }
    long aggregateId = Long.parseLong(correlation[1]);
    if (ORGANIZATION_SAGA.equals(correlation[0])) {
      applyOrganization(aggregateId, envelope);
    } else if (INVITATION_SAGA.equals(correlation[0])) {
      applyInvitation(aggregateId, envelope);
    } else {
      throw new IllegalArgumentException("Unknown membership saga type.");
    }
  }

  private void applyOrganization(long organizationId, IntegrationEnvelope envelope) {
    Organization organization =
        organizations
            .findById(organizationId)
            .orElseThrow(() -> new ResourceNotFoundException("Organization", organizationId));
    if (organization.snapshot().status() != OrganizationStatus.PROVISIONING) {
      if (LOGGER.isTraceEnabled()) {
        LOGGER.trace(
            "CMS organization membership result ignored organizationId={} currentStatus={} "
                + "messageId={} correlationId={}",
            organizationId,
            organization.snapshot().status(),
            envelope.messageId(),
            envelope.correlationId());
      }
      return;
    }
    Long userId = number(envelope.payload(), "userId");
    if (isSuccess(envelope)) {
      ensureProjection(
          number(envelope.payload(), "organizationId"),
          userId,
          role(envelope.payload()),
          envelope.occurredAt());
      organization.completeProvisioning(userId, envelope.occurredAt());
      if (LOGGER.isTraceEnabled()) {
        LOGGER.trace(
            "CMS organization provisioning completed organizationId={} userId={} role={} "
                + "messageId={} correlationId={} status={}",
            organizationId,
            userId,
            role(envelope.payload()),
            envelope.messageId(),
            envelope.correlationId(),
            OrganizationStatus.APPROVED);
      }
    } else {
      organization.failProvisioning(error(envelope.payload()), userId, envelope.occurredAt());
      if (LOGGER.isTraceEnabled()) {
        LOGGER.trace(
            "CMS organization provisioning failed organizationId={} userId={} errorCode={} "
                + "messageId={} correlationId={} status={}",
            organizationId,
            userId,
            error(envelope.payload()),
            envelope.messageId(),
            envelope.correlationId(),
            OrganizationStatus.PROVISIONING_FAILED);
      }
    }
    organizations.save(organization);
  }

  private void applyInvitation(long invitationId, IntegrationEnvelope envelope) {
    OrganizationInvitation invitation =
        invitations
            .findById(invitationId)
            .orElseThrow(() -> new ResourceNotFoundException("Invitation", invitationId));
    InvitationSnapshot snapshot = invitation.snapshot();
    if (snapshot.status() != InvitationStatus.ACCEPTING) {
      return;
    }
    Long userId = number(envelope.payload(), "userId");
    if (isSuccess(envelope)) {
      ensureProjection(
          snapshot.organizationId(), userId, role(envelope.payload()), envelope.occurredAt());
      invitation.completeAcceptance(envelope.occurredAt());
    } else {
      invitation.failAcceptance(error(envelope.payload()), envelope.occurredAt());
    }
    invitations.save(invitation);
  }

  private void ensureProjection(
      Long organizationId, Long userId, OrganizationRole role, Instant now) {
    OrganizationMembership membership =
        memberships
            .find(organizationId, userId)
            .orElseGet(
                () ->
                    OrganizationMembership.rehydrate(
                        new MembershipSnapshot(
                            SnowflakeIdGenerator.systemDefault().nextId(),
                            organizationId,
                            userId,
                            role,
                            true,
                            0L,
                            now,
                            userId,
                            now,
                            userId)));
    membership.activate(role, userId, now);
    memberships.save(membership);
  }

  private static void validate(IntegrationEnvelope envelope) {
    boolean supportedType =
        "OrganizationMembershipEnsured".equals(envelope.messageType())
            || "OrganizationMembershipRejected".equals(envelope.messageType());
    if (!supportedType || envelope.schemaVersion() != 1) {
      throw new IllegalArgumentException("Unsupported membership result envelope.");
    }
  }

  private static boolean isSuccess(IntegrationEnvelope envelope) {
    return "OrganizationMembershipEnsured".equals(envelope.messageType());
  }

  private static Long number(Map<String, Object> payload, String key) {
    Object value = payload.get(key);
    if (!(value instanceof Number number)) {
      throw new IllegalArgumentException("Missing numeric payload field: " + key);
    }
    return number.longValue();
  }

  private static OrganizationRole role(Map<String, Object> payload) {
    return OrganizationRole.valueOf(String.valueOf(payload.get("role")));
  }

  private static String error(Map<String, Object> payload) {
    return String.valueOf(payload.getOrDefault("errorCode", "AUTH_REJECTED"));
  }
}
