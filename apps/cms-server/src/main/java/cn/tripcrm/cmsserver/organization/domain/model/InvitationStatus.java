package cn.tripcrm.cmsserver.organization.domain.model;

/** Invitation acceptance lifecycle states. */
public enum InvitationStatus {
  PENDING,
  ACCEPTING,
  ACCEPTED,
  EXPIRED,
  ACCEPTANCE_FAILED
}
