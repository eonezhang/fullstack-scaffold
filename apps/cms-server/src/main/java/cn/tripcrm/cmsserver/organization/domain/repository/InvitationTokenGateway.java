package cn.tripcrm.cmsserver.organization.domain.repository;

import cn.tripcrm.cmsserver.organization.domain.model.InvitationToken;

/** Secure invitation token generation and hashing port. */
public interface InvitationTokenGateway {

  /**
   * Issues a cryptographically random token and hash.
   *
   * @return invitation token pair
   */
  InvitationToken issue();

  /**
   * Hashes a presented token for lookup.
   *
   * @param rawToken presented secret token
   * @return lowercase SHA-256 hash
   */
  String hash(String rawToken);
}
