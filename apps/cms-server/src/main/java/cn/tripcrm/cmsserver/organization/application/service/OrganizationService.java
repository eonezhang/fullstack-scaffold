package cn.tripcrm.cmsserver.organization.application.service;

import java.time.Instant;
import java.util.Collection;
import java.util.Map;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cn.tripcrm.cmsserver.organization.application.dto.ApplyOrganizationCommand;
import cn.tripcrm.cmsserver.organization.application.dto.OrganizationView;
import cn.tripcrm.cmsserver.organization.domain.model.Organization;
import cn.tripcrm.cmsserver.organization.domain.model.OrganizationStatus;
import cn.tripcrm.cmsserver.organization.domain.repository.IntegrationOutbox;
import cn.tripcrm.cmsserver.organization.domain.repository.OrganizationRepository;
import cn.tripcrm.common.exception.ResourceNotFoundException;
import cn.tripcrm.common.id.SnowflakeIdGenerator;
import cn.tripcrm.common.integration.IntegrationEnvelope;

/** Orchestrates organization application, review, and provisioning. */
@Service
public class OrganizationService {

  private static final Logger LOGGER = LoggerFactory.getLogger(OrganizationService.class);
  private static final int SCHEMA_VERSION = 1;

  private final OrganizationRepository organizations;
  private final IntegrationOutbox outbox;

  /**
   * Creates the organization service.
   *
   * @param organizations organization persistence
   * @param outbox transactional command outbox
   */
  public OrganizationService(OrganizationRepository organizations, IntegrationOutbox outbox) {
    this.organizations = organizations;
    this.outbox = outbox;
  }

  /**
   * Submits a new application.
   *
   * @param command application form
   * @param applicantUserId authenticated global user identifier
   * @return pending organization view
   */
  @Transactional
  public OrganizationView apply(ApplyOrganizationCommand command, Long applicantUserId) {
    Organization organization =
        Organization.apply(
            SnowflakeIdGenerator.systemDefault().nextId(),
            command.name(),
            command.slug(),
            command.contactEmail(),
            command.description(),
            applicantUserId,
            Instant.now());
    return OrganizationView.from(organizations.save(organization).snapshot());
  }

  /**
   * Lists applications, optionally filtered by lifecycle state.
   *
   * @param status optional status
   * @return application views
   */
  @Transactional(readOnly = true)
  public Collection<OrganizationView> list(OrganizationStatus status) {
    return organizations.findAll(status).stream()
        .map(Organization::snapshot)
        .map(OrganizationView::from)
        .toList();
  }

  /**
   * Gets an organization lifecycle view.
   *
   * @param id organization identifier
   * @return organization view
   */
  @Transactional(readOnly = true)
  public OrganizationView get(Long id) {
    return OrganizationView.from(requireOrganization(id).snapshot());
  }

  /**
   * Begins or retries ADMIN membership provisioning.
   *
   * @param id organization identifier
   * @param sysadminId approving sysadmin identifier
   * @return provisioning organization view
   */
  @Transactional
  public OrganizationView approve(Long id, Long sysadminId) {
    Instant now = Instant.now();
    if (LOGGER.isTraceEnabled()) {
      LOGGER.trace(
          "Organization approval requested organizationId={} sysadminId={}", id, sysadminId);
    }
    Organization organization = requireOrganization(id);
    OrganizationStatus previousStatus = organization.snapshot().status();
    organization.beginProvisioning(sysadminId, now);
    Organization saved = organizations.save(organization);
    Long userId = saved.snapshot().applicantUserId();
    if (LOGGER.isTraceEnabled()) {
      LOGGER.trace(
          "Organization approval moved to provisioning organizationId={} applicantUserId={} "
              + "sysadminId={} previousStatus={} currentStatus={}",
          id,
          userId,
          sysadminId,
          previousStatus,
          saved.snapshot().status());
    }
    enqueueMembership(id, userId, "ADMIN", "ORGANIZATION", id, sysadminId, now);
    return OrganizationView.from(saved.snapshot());
  }

  /**
   * Rejects a pending application.
   *
   * @param id organization identifier
   * @param reason required rejection reason
   * @param sysadminId rejecting sysadmin identifier
   * @return rejected organization view
   */
  @Transactional
  public OrganizationView reject(Long id, String reason, Long sysadminId) {
    Organization organization = requireOrganization(id);
    organization.reject(reason, sysadminId, Instant.now());
    return OrganizationView.from(organizations.save(organization).snapshot());
  }

  private Organization requireOrganization(Long id) {
    return organizations
        .findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Organization", id));
  }

  private void enqueueMembership(
      Long organizationId,
      Long userId,
      String role,
      String aggregateType,
      Long aggregateId,
      Long actorId,
      Instant now) {
    String messageId = UUID.randomUUID().toString();
    String correlationId = aggregateType + ':' + aggregateId + ':' + messageId;
    if (LOGGER.isTraceEnabled()) {
      LOGGER.trace(
          "Organization approval enqueue membership command organizationId={} userId={} role={} "
              + "aggregateType={} aggregateId={} actorId={} messageId={} correlationId={}",
          organizationId,
          userId,
          role,
          aggregateType,
          aggregateId,
          actorId,
          messageId,
          correlationId);
    }
    IntegrationEnvelope envelope =
        new IntegrationEnvelope(
            messageId,
            "EnsureOrganizationMembership",
            SCHEMA_VERSION,
            correlationId,
            now,
            Map.of("organizationId", organizationId, "userId", userId, "role", role));
    outbox.enqueue(envelope, aggregateType, aggregateId, actorId);
  }
}
