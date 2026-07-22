package cn.tripcrm.cmsserver.organization.infrastructure.persistence.jpa;

import java.util.Collection;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import cn.tripcrm.cmsserver.organization.infrastructure.persistence.entity.OrganizationInvitationPO;

/** Spring Data invitation persistence. */
public interface InvitationJpaRepository extends JpaRepository<OrganizationInvitationPO, Long> {

  /**
   * Finds an invitation by secret token hash.
   *
   * @param tokenHash SHA-256 token hash
   * @return matching invitation, if present
   */
  Optional<OrganizationInvitationPO> findByTokenHash(String tokenHash);

  /**
   * Lists invitations for an organization.
   *
   * @param organizationId organization identifier
   * @return organization invitations
   */
  Collection<OrganizationInvitationPO> findAllByOrganizationIdOrderByCreatedAtDesc(
      Long organizationId);
}
