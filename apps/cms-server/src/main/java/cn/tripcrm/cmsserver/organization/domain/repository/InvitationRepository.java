package cn.tripcrm.cmsserver.organization.domain.repository;

import java.util.Collection;
import java.util.Optional;

import cn.tripcrm.cmsserver.organization.domain.model.OrganizationInvitation;

/** Persistence port for invitation aggregates. */
public interface InvitationRepository {

  /**
   * Finds an invitation by secret token hash.
   *
   * @param tokenHash SHA-256 token hash
   * @return matching aggregate, if present
   */
  Optional<OrganizationInvitation> findByTokenHash(String tokenHash);

  /**
   * Finds an invitation by identifier.
   *
   * @param id invitation identifier
   * @return matching aggregate, if present
   */
  Optional<OrganizationInvitation> findById(Long id);

  /**
   * Lists invitations for one organization.
   *
   * @param organizationId organization identifier
   * @return invitation aggregates
   */
  Collection<OrganizationInvitation> findAllByOrganizationId(Long organizationId);

  /**
   * Saves an invitation.
   *
   * @param invitation invitation aggregate
   * @return persisted aggregate
   */
  OrganizationInvitation save(OrganizationInvitation invitation);
}
