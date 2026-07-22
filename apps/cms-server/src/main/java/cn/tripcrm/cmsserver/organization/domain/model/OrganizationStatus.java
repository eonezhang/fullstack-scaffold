package cn.tripcrm.cmsserver.organization.domain.model;

/** Organization approval and provisioning lifecycle states. */
public enum OrganizationStatus {
  PENDING_APPROVAL,
  PROVISIONING,
  APPROVED,
  REJECTED,
  PROVISIONING_FAILED
}
