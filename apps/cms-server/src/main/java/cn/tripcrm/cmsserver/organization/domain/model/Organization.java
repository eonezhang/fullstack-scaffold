package cn.tripcrm.cmsserver.organization.domain.model;

import java.time.Instant;
import java.util.Locale;
import java.util.regex.Pattern;

import cn.tripcrm.cmsserver.organization.domain.exception.OrganizationStateException;
import cn.tripcrm.common.exception.BadRequestException;

/** Aggregate root controlling the organization approval lifecycle. */
public final class Organization {

  private static final Pattern SLUG_PATTERN = Pattern.compile("[a-z0-9]+(?:-[a-z0-9]+)*");

  private final Long id;
  private final String name;
  private final String slug;
  private final String contactEmail;
  private final String description;
  private final Long applicantUserId;
  private final Instant createdAt;
  private final Long createdBy;
  private OrganizationStatus status;
  private String rejectionReason;
  private String failureReason;
  private final Long version;
  private Instant updatedAt;
  private Long updatedBy;

  private Organization(OrganizationSnapshot snapshot) {
    id = snapshot.id();
    name = snapshot.name();
    slug = snapshot.slug();
    contactEmail = snapshot.contactEmail();
    description = snapshot.description();
    applicantUserId = snapshot.applicantUserId();
    status = snapshot.status();
    rejectionReason = snapshot.rejectionReason();
    failureReason = snapshot.failureReason();
    version = snapshot.version();
    createdAt = snapshot.createdAt();
    createdBy = snapshot.createdBy();
    updatedAt = snapshot.updatedAt();
    updatedBy = snapshot.updatedBy();
  }

  /**
   * Submits a new organization application.
   *
   * @param id application-generated identifier
   * @param name organization display name
   * @param slug URL-safe slug
   * @param contactEmail contact email
   * @param description optional description
   * @param applicantUserId authenticated applicant identifier
   * @param now submission instant
   * @return pending organization aggregate
   */
  public static Organization apply(
      Long id,
      String name,
      String slug,
      String contactEmail,
      String description,
      Long applicantUserId,
      Instant now) {
    String normalizedSlug = slug.trim().toLowerCase(Locale.ROOT);
    if (!SLUG_PATTERN.matcher(normalizedSlug).matches()) {
      throw new BadRequestException("Slug must be URL-safe lowercase words separated by hyphens.");
    }
    return new Organization(
        new OrganizationSnapshot(
            id,
            name.trim(),
            normalizedSlug,
            contactEmail.trim(),
            description,
            applicantUserId,
            OrganizationStatus.PENDING_APPROVAL,
            null,
            null,
            0L,
            now,
            applicantUserId,
            now,
            applicantUserId));
  }

  /**
   * Rehydrates an aggregate.
   *
   * @param snapshot persisted snapshot
   * @return organization aggregate
   */
  public static Organization rehydrate(OrganizationSnapshot snapshot) {
    return new Organization(snapshot);
  }

  /**
   * Begins or retries authoritative ADMIN provisioning.
   *
   * @param actorId approving sysadmin identifier
   * @param now transition instant
   */
  @SuppressWarnings("PMD.NullAssignment")
  public void beginProvisioning(Long actorId, Instant now) {
    if (status != OrganizationStatus.PENDING_APPROVAL
        && status != OrganizationStatus.PROVISIONING_FAILED) {
      throw new OrganizationStateException("Organization cannot be approved from " + status + '.');
    }
    status = OrganizationStatus.PROVISIONING;
    failureReason = null;
    touch(actorId, now);
  }

  /**
   * Rejects a pending application permanently.
   *
   * @param reason required rejection reason
   * @param actorId rejecting sysadmin identifier
   * @param now transition instant
   */
  public void reject(String reason, Long actorId, Instant now) {
    if (status != OrganizationStatus.PENDING_APPROVAL) {
      throw new OrganizationStateException("Organization cannot be rejected from " + status + '.');
    }
    if (reason == null || reason.isBlank()) {
      throw new BadRequestException("A rejection reason is required.");
    }
    status = OrganizationStatus.REJECTED;
    rejectionReason = reason.trim();
    touch(actorId, now);
  }

  /**
   * Completes provisioning after auth confirms ADMIN membership.
   *
   * @param actorId projected administrator user identifier
   * @param now transition instant
   */
  @SuppressWarnings("PMD.NullAssignment")
  public void completeProvisioning(Long actorId, Instant now) {
    requireProvisioning();
    status = OrganizationStatus.APPROVED;
    failureReason = null;
    touch(actorId, now);
  }

  /**
   * Records an explicit auth rejection while retaining retry eligibility.
   *
   * @param reason auth failure code
   * @param actorId processing actor identifier
   * @param now transition instant
   */
  public void failProvisioning(String reason, Long actorId, Instant now) {
    requireProvisioning();
    status = OrganizationStatus.PROVISIONING_FAILED;
    failureReason = reason;
    touch(actorId, now);
  }

  /**
   * Checks whether this organization is active.
   *
   * @return true only after successful provisioning
   */
  public boolean isApproved() {
    return status == OrganizationStatus.APPROVED;
  }

  /**
   * Captures current aggregate state.
   *
   * @return immutable organization snapshot
   */
  public OrganizationSnapshot snapshot() {
    return new OrganizationSnapshot(
        id,
        name,
        slug,
        contactEmail,
        description,
        applicantUserId,
        status,
        rejectionReason,
        failureReason,
        version,
        createdAt,
        createdBy,
        updatedAt,
        updatedBy);
  }

  private void requireProvisioning() {
    if (status != OrganizationStatus.PROVISIONING) {
      throw new OrganizationStateException("Organization is not provisioning.");
    }
  }

  private void touch(Long actorId, Instant now) {
    updatedAt = now;
    updatedBy = actorId;
  }
}
