package cn.tripcrm.cmsserver.organization.application.dto;

import cn.tripcrm.cmsserver.organization.domain.model.OrganizationSnapshot;
import cn.tripcrm.cmsserver.organization.domain.model.OrganizationStatus;

/** Query representation of an organization lifecycle. */
public record OrganizationView(
    Long id,
    String name,
    String slug,
    String contactEmail,
    String description,
    Long applicantUserId,
    OrganizationStatus status,
    String rejectionReason,
    String failureReason) {

  /**
   * Creates a query view from an aggregate snapshot.
   *
   * @param snapshot organization snapshot
   * @return query view
   */
  public static OrganizationView from(OrganizationSnapshot snapshot) {
    return new OrganizationView(
        snapshot.id(),
        snapshot.name(),
        snapshot.slug(),
        snapshot.contactEmail(),
        snapshot.description(),
        snapshot.applicantUserId(),
        snapshot.status(),
        snapshot.rejectionReason(),
        snapshot.failureReason());
  }
}
