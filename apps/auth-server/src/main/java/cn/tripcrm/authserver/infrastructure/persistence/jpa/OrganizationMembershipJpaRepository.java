package cn.tripcrm.authserver.infrastructure.persistence.jpa;

import java.util.Collection;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import cn.tripcrm.authserver.infrastructure.persistence.entity.OrganizationMembershipPO;

/** Spring Data access to authoritative organization memberships. */
public interface OrganizationMembershipJpaRepository
    extends JpaRepository<OrganizationMembershipPO, Long> {

  /**
   * Finds all memberships held by a user.
   *
   * @param userId user identifier
   * @return user memberships
   */
  Collection<OrganizationMembershipPO> findAllByUserId(Long userId);

  /**
   * Finds one organization membership.
   *
   * @param organizationId organization identifier
   * @param userId user identifier
   * @return matching membership, if present
   */
  Optional<OrganizationMembershipPO> findByOrganizationIdAndUserId(
      Long organizationId, Long userId);
}
