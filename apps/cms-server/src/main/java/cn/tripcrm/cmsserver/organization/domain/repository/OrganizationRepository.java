package cn.tripcrm.cmsserver.organization.domain.repository;

import java.util.Collection;
import java.util.Optional;

import cn.tripcrm.cmsserver.organization.domain.model.Organization;
import cn.tripcrm.cmsserver.organization.domain.model.OrganizationStatus;

/** Persistence port for organization aggregates. */
public interface OrganizationRepository {

  /**
   * Finds an organization.
   *
   * @param id organization identifier
   * @return matching aggregate, if present
   */
  Optional<Organization> findById(Long id);

  /**
   * Lists organizations, optionally filtered by status.
   *
   * @param status optional lifecycle status
   * @return matching aggregates
   */
  Collection<Organization> findAll(OrganizationStatus status);

  /**
   * Saves an aggregate.
   *
   * @param organization aggregate to persist
   * @return persisted aggregate
   */
  Organization save(Organization organization);
}
