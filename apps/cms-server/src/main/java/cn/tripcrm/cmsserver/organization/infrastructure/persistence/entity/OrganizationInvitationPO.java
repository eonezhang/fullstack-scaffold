package cn.tripcrm.cmsserver.organization.infrastructure.persistence.entity;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import cn.tripcrm.cmsserver.organization.domain.model.InvitationSnapshot;
import cn.tripcrm.cmsserver.organization.domain.model.InvitationStatus;
import cn.tripcrm.cmsserver.organization.domain.model.OrganizationRole;

/** JPA persistence representation of an invitation aggregate. */
@Entity
@Table(name = "organization_invitations")
public class OrganizationInvitationPO {

  @Id private Long id;

  @Column(name = "organization_id", nullable = false)
  private Long organizationId;

  @Column(name = "invited_email", nullable = false)
  private String invitedEmail;

  @Column(name = "normalized_email", nullable = false)
  private String normalizedEmail;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private OrganizationRole role;

  @Column(name = "token_hash", nullable = false)
  private String tokenHash;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private InvitationStatus status;

  @Column(name = "expires_at", nullable = false)
  private Instant expiresAt;

  @Column(name = "accepting_user_id")
  private Long acceptingUserId;

  @Column(name = "failure_reason")
  private String failureReason;

  @Version private Long version;

  @Column(name = "created_at", nullable = false)
  private Instant createdAt;

  @Column(name = "created_by", nullable = false)
  private Long createdBy;

  @Column(name = "updated_at", nullable = false)
  private Instant updatedAt;

  @Column(name = "updated_by", nullable = false)
  private Long updatedBy;

  protected OrganizationInvitationPO() {}

  /**
   * Creates a persistence row from a domain snapshot.
   *
   * @param snapshot invitation snapshot
   * @return persistence row
   */
  @SuppressWarnings("PMD.NullAssignment")
  public static OrganizationInvitationPO fromSnapshot(InvitationSnapshot snapshot) {
    OrganizationInvitationPO invitation = new OrganizationInvitationPO();
    invitation.apply(snapshot);
    invitation.version = null;
    return invitation;
  }

  /**
   * Applies mutated invitation state.
   *
   * @param snapshot invitation snapshot
   */
  public void apply(InvitationSnapshot snapshot) {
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
   * Converts this row to a persistence-neutral snapshot.
   *
   * @return invitation snapshot
   */
  public InvitationSnapshot toSnapshot() {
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
}
