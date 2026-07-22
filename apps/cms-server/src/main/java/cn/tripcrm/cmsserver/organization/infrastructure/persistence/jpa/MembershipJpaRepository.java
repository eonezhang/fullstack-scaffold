package cn.tripcrm.cmsserver.organization.infrastructure.persistence.jpa;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import cn.tripcrm.cmsserver.organization.domain.model.OrganizationRole;
import cn.tripcrm.cmsserver.organization.infrastructure.persistence.entity.OrganizationMembershipPO;

/** Spring Data membership projection persistence. */
public interface MembershipJpaRepository extends JpaRepository<OrganizationMembershipPO, Long> {

  /**
   * Finds one projected membership.
   *
   * @param organizationId organization identifier
   * @param userId user identifier
   * @return matching projection, if present
   */
  Optional<OrganizationMembershipPO> findByOrganizationIdAndUserId(
      Long organizationId, Long userId);

  /**
   * Checks active role authorization.
   *
   * @param organizationId organization identifier
   * @param userId user identifier
   * @param role required role
   * @param active active state
   * @return true when projected authorization exists
   */
  boolean existsByOrganizationIdAndUserIdAndRoleAndActive(
      Long organizationId, Long userId, OrganizationRole role, boolean active);
}
