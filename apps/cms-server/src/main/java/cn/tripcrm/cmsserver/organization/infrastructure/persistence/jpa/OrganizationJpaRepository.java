package cn.tripcrm.cmsserver.organization.infrastructure.persistence.jpa;

import java.util.Collection;

import org.springframework.data.jpa.repository.JpaRepository;

import cn.tripcrm.cmsserver.organization.domain.model.OrganizationStatus;
import cn.tripcrm.cmsserver.organization.infrastructure.persistence.entity.OrganizationPO;

/** Spring Data organization persistence. */
public interface OrganizationJpaRepository extends JpaRepository<OrganizationPO, Long> {

  /**
   * Lists applications by status.
   *
   * @param status requested status
   * @return matching organizations
   */
  Collection<OrganizationPO> findAllByStatusOrderByCreatedAtDesc(OrganizationStatus status);

  /**
   * Lists all applications newest first.
   *
   * @return all organizations
   */
  Collection<OrganizationPO> findAllByOrderByCreatedAtDesc();
}
