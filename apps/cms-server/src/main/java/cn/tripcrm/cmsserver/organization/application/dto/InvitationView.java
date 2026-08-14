package cn.tripcrm.cmsserver.organization.application.dto;

import java.time.Instant;

import cn.tripcrm.cmsserver.organization.domain.model.InvitationSnapshot;
import cn.tripcrm.cmsserver.organization.domain.model.InvitationStatus;
import cn.tripcrm.cmsserver.organization.domain.model.OrganizationRole;

/** Query representation of an invitation lifecycle. */
public record InvitationView(
    Long id,
    String organizationId,
    String invitedEmail,
    OrganizationRole role,
    InvitationStatus status,
    Instant expiresAt,
    String failureReason) {

  /**
   * Creates a query view without exposing the token hash.
   *
   * @param snapshot invitation snapshot
   * @return invitation view
   */
  public static InvitationView from(InvitationSnapshot snapshot) {
    return new InvitationView(
        snapshot.id(),
        String.valueOf(snapshot.organizationId()),
        snapshot.invitedEmail(),
        snapshot.role(),
        snapshot.status(),
        snapshot.expiresAt(),
        snapshot.failureReason());
  }
}
