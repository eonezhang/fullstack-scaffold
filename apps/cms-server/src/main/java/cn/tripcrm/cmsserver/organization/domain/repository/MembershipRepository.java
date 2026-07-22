package cn.tripcrm.cmsserver.organization.domain.repository;

import java.util.Optional;

import cn.tripcrm.cmsserver.organization.domain.model.OrganizationMembership;

/** Persistence port for CMS membership projections. */
public interface MembershipRepository {

  /**
   * Finds one projected membership.
   *
   * @param organizationId organization identifier
   * @param userId user identifier
   * @return matching projection, if present
   */
  Optional<OrganizationMembership> find(Long organizationId, Long userId);

  /**
   * Checks active organization administration authorization.
   *
   * @param organizationId organization identifier
   * @param userId user identifier
   * @return true when the user is an active ADMIN
   */
  boolean isActiveAdmin(Long organizationId, Long userId);

  /**
   * Saves a projection.
   *
   * @param membership projection to persist
   * @return persisted projection
   */
  OrganizationMembership save(OrganizationMembership membership);
}
