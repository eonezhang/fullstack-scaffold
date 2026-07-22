package cn.tripcrm.cmsserver.organization.domain.repository;

/** Outbound invitation email port. */
public interface EmailGateway {

  /**
   * Sends an invitation acceptance link.
   *
   * @param email invited email
   * @param organizationName organization display name
   * @param acceptanceLink frontend acceptance link
   */
  void sendInvitation(String email, String organizationName, String acceptanceLink);
}
