package cn.tripcrm.cmsserver.organization.domain.model;

import java.time.Instant;
import java.util.Locale;

import cn.tripcrm.cmsserver.organization.domain.exception.OrganizationStateException;
import cn.tripcrm.common.exception.BadRequestException;

/** Aggregate root controlling single-use invitation acceptance. */
public final class OrganizationInvitation {

  private final Long id;
  private final Long organizationId;
  private final String invitedEmail;
  private final String normalizedEmail;
  private final OrganizationRole role;
  private final String tokenHash;
  private final Instant expiresAt;
  private final Instant createdAt;
  private final Long createdBy;
  private InvitationStatus status;
  private Long acceptingUserId;
  private String failureReason;
  private final Long version;
  private Instant updatedAt;
  private Long updatedBy;

  private OrganizationInvitation(InvitationSnapshot snapshot) {
    id = snapshot.id();
    organizationId = snapshot.organizationId();
    invitedEmail = snapshot.invitedEmail();
    normalizedEmail = snapshot.normalizedEmail();
    role = snapshot.role();
    tokenHash = snapshot.tokenHash();
    status = snapshot.status();
    expiresAt = snapshot.expiresAt();
    acceptingUserId = snapshot.acceptingUserId();
    failureReason = snapshot.failureReason();
    version = snapshot.version();
    createdAt = snapshot.createdAt();
    createdBy = snapshot.createdBy();
    updatedAt = snapshot.updatedAt();
    updatedBy = snapshot.updatedBy();
  }

  /**
   * Issues a seven-day invitation.
   *
   * @param snapshot validated initial snapshot
   * @return pending invitation aggregate
   */
  public static OrganizationInvitation issue(InvitationSnapshot snapshot) {
    if (snapshot.expiresAt().isAfter(snapshot.createdAt().plusSeconds(7L * 24L * 60L * 60L))) {
      throw new BadRequestException("Invitation expiry cannot exceed seven days.");
    }
    return new OrganizationInvitation(snapshot);
  }

  /**
   * Rehydrates an invitation.
   *
   * @param snapshot persisted snapshot
   * @return invitation aggregate
   */
  public static OrganizationInvitation rehydrate(InvitationSnapshot snapshot) {
    return new OrganizationInvitation(snapshot);
  }

  /**
   * Begins or retries acceptance for the matching authenticated email.
   *
   * @param userId authenticated global user identifier
   * @param email authenticated JWT email
   * @param now acceptance instant
   */
  @SuppressWarnings("PMD.NullAssignment")
  public void beginAcceptance(Long userId, String email, Instant now) {
    if (!now.isBefore(expiresAt)) {
      status = InvitationStatus.EXPIRED;
      touch(userId, now);
      throw new OrganizationStateException("Invitation has expired.");
    }
    if (status != InvitationStatus.PENDING && status != InvitationStatus.ACCEPTANCE_FAILED) {
      throw new OrganizationStateException("Invitation cannot be accepted from " + status + '.');
    }
    if (!normalizedEmail.equals(email.trim().toLowerCase(Locale.ROOT))) {
      throw new BadRequestException("Authenticated email does not match the invitation.");
    }
    status = InvitationStatus.ACCEPTING;
    acceptingUserId = userId;
    failureReason = null;
    touch(userId, now);
  }

  /**
   * Completes acceptance after auth confirms membership.
   *
   * @param now completion instant
   */
  @SuppressWarnings("PMD.NullAssignment")
  public void completeAcceptance(Instant now) {
    requireAccepting();
    status = InvitationStatus.ACCEPTED;
    failureReason = null;
    touch(acceptingUserId, now);
  }

  /**
   * Records an explicit auth rejection while retaining retry eligibility until expiry.
   *
   * @param reason auth failure code
   * @param now failure instant
   */
  public void failAcceptance(String reason, Instant now) {
    requireAccepting();
    status = InvitationStatus.ACCEPTANCE_FAILED;
    failureReason = reason;
    touch(acceptingUserId, now);
  }

  /**
   * Captures current invitation state.
   *
   * @return immutable invitation snapshot
   */
  public InvitationSnapshot snapshot() {
    return new InvitationSnapshot(
        id,
        organizationId,
        invitedEmail,
        normalizedEmail,
        role,
        tokenHash,
        status,
        expiresAt,
        acceptingUserId,
        failureReason,
        version,
        createdAt,
        createdBy,
        updatedAt,
        updatedBy);
  }

  private void requireAccepting() {
    if (status != InvitationStatus.ACCEPTING) {
      throw new OrganizationStateException("Invitation is not accepting.");
    }
  }

  private void touch(Long actorId, Instant now) {
    updatedAt = now;
    updatedBy = actorId;
  }
}
