package cn.tripcrm.cmsserver.organization.infrastructure.persistence;

import java.util.Collection;
import java.util.Optional;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Repository;

import cn.tripcrm.cmsserver.organization.domain.model.Organization;
import cn.tripcrm.cmsserver.organization.domain.model.OrganizationStatus;
import cn.tripcrm.cmsserver.organization.domain.repository.OrganizationRepository;
import cn.tripcrm.cmsserver.organization.infrastructure.assembler.OrganizationPersistenceAssembler;
import cn.tripcrm.cmsserver.organization.infrastructure.persistence.jpa.OrganizationJpaRepository;
import cn.tripcrm.common.exception.ConflictException;

/** JPA adapter for organization aggregates. */
@Repository
public class JpaOrganizationRepository implements OrganizationRepository {

  private final OrganizationJpaRepository repository;
  private final OrganizationPersistenceAssembler assembler;

  /**
   * Creates the organization repository adapter.
   *
   * @param repository Spring Data repository
   * @param assembler persistence assembler
   */
  public JpaOrganizationRepository(
      OrganizationJpaRepository repository, OrganizationPersistenceAssembler assembler) {
    this.repository = repository;
    this.assembler = assembler;
  }

  /** {@inheritDoc} */
  @Override
  public Optional<Organization> findById(Long id) {
    return repository.findById(id).map(assembler::toDomain);
  }

  /** {@inheritDoc} */
  @Override
  public Collection<Organization> findAll(OrganizationStatus status) {
    return (status == null
            ? repository.findAllByOrderByCreatedAtDesc()
            : repository.findAllByStatusOrderByCreatedAtDesc(status))
        .stream().map(assembler::toDomain).toList();
  }

  /** {@inheritDoc} */
  @Override
  public Organization save(Organization organization) {
    try {
      var existing = repository.findById(organization.snapshot().id());
      var row = existing.orElseGet(() -> assembler.toPersistence(organization));
      existing.ifPresent(value -> value.apply(organization.snapshot()));
      return assembler.toDomain(repository.save(row));
    } catch (DataIntegrityViolationException exception) {
      throw new ConflictException("An active organization already uses this slug.");
    }
  }
}
