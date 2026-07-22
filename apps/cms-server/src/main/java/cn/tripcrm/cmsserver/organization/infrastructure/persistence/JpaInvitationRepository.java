package cn.tripcrm.cmsserver.organization.infrastructure.persistence;

import java.util.Collection;
import java.util.Optional;

import org.springframework.stereotype.Repository;

import cn.tripcrm.cmsserver.organization.domain.model.OrganizationInvitation;
import cn.tripcrm.cmsserver.organization.domain.repository.InvitationRepository;
import cn.tripcrm.cmsserver.organization.infrastructure.assembler.OrganizationPersistenceAssembler;
import cn.tripcrm.cmsserver.organization.infrastructure.persistence.jpa.InvitationJpaRepository;

/** JPA adapter for invitation aggregates. */
@Repository
public class JpaInvitationRepository implements InvitationRepository {

  private final InvitationJpaRepository repository;
  private final OrganizationPersistenceAssembler assembler;

  /**
   * Creates the invitation repository adapter.
   *
   * @param repository Spring Data repository
   * @param assembler persistence assembler
   */
  public JpaInvitationRepository(
      InvitationJpaRepository repository, OrganizationPersistenceAssembler assembler) {
    this.repository = repository;
    this.assembler = assembler;
  }

  /** {@inheritDoc} */
  @Override
  public Optional<OrganizationInvitation> findByTokenHash(String tokenHash) {
    return repository.findByTokenHash(tokenHash).map(assembler::toDomain);
  }

  /** {@inheritDoc} */
  @Override
  public Optional<OrganizationInvitation> findById(Long id) {
    return repository.findById(id).map(assembler::toDomain);
  }

  /** {@inheritDoc} */
  @Override
  public Collection<OrganizationInvitation> findAllByOrganizationId(Long organizationId) {
    return repository.findAllByOrganizationIdOrderByCreatedAtDesc(organizationId).stream()
        .map(assembler::toDomain)
        .toList();
  }

  /** {@inheritDoc} */
  @Override
  public OrganizationInvitation save(OrganizationInvitation invitation) {
    var existing = repository.findById(invitation.snapshot().id());
    var row = existing.orElseGet(() -> assembler.toPersistence(invitation));
    existing.ifPresent(value -> value.apply(invitation.snapshot()));
    return assembler.toDomain(repository.save(row));
  }
}
