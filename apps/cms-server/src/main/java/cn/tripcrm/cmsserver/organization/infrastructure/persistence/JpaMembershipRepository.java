package cn.tripcrm.cmsserver.organization.infrastructure.persistence;

import java.util.Optional;

import org.springframework.stereotype.Repository;

import cn.tripcrm.cmsserver.organization.domain.model.OrganizationMembership;
import cn.tripcrm.cmsserver.organization.domain.model.OrganizationRole;
import cn.tripcrm.cmsserver.organization.domain.repository.MembershipRepository;
import cn.tripcrm.cmsserver.organization.infrastructure.assembler.OrganizationPersistenceAssembler;
import cn.tripcrm.cmsserver.organization.infrastructure.persistence.jpa.MembershipJpaRepository;

/** JPA adapter for membership projections. */
@Repository
public class JpaMembershipRepository implements MembershipRepository {

  private final MembershipJpaRepository repository;
  private final OrganizationPersistenceAssembler assembler;

  /**
   * Creates the projection repository adapter.
   *
   * @param repository Spring Data repository
   * @param assembler persistence assembler
   */
  public JpaMembershipRepository(
      MembershipJpaRepository repository, OrganizationPersistenceAssembler assembler) {
    this.repository = repository;
    this.assembler = assembler;
  }

  /** {@inheritDoc} */
  @Override
  public Optional<OrganizationMembership> find(Long organizationId, Long userId) {
    return repository
        .findByOrganizationIdAndUserId(organizationId, userId)
        .map(assembler::toDomain);
  }

  /** {@inheritDoc} */
  @Override
  public boolean isActiveAdmin(Long organizationId, Long userId) {
    return repository.existsByOrganizationIdAndUserIdAndRoleAndActive(
        organizationId, userId, OrganizationRole.ADMIN, true);
  }

  /** {@inheritDoc} */
  @Override
  public OrganizationMembership save(OrganizationMembership membership) {
    var snapshot = membership.snapshot();
    var existing =
        repository.findByOrganizationIdAndUserId(snapshot.organizationId(), snapshot.userId());
    var row = existing.orElseGet(() -> assembler.toPersistence(membership));
    existing.ifPresent(value -> value.apply(snapshot));
    return assembler.toDomain(repository.save(row));
  }
}
