package cn.tripcrm.authserver.infrastructure.persistence;

import java.util.Optional;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Repository;

import cn.tripcrm.authserver.domain.model.UserAccount;
import cn.tripcrm.authserver.domain.repository.UserAccountRepository;
import cn.tripcrm.authserver.infrastructure.persistence.entity.UserAccountPO;
import cn.tripcrm.authserver.infrastructure.persistence.jpa.UserAccountJpaRepository;
import cn.tripcrm.common.exception.ConflictException;

/** JPA adapter for global user registration and lookup. */
@Repository
public class JpaUserAccountRepository implements UserAccountRepository {

  private final UserAccountJpaRepository repository;

  /**
   * Creates the repository adapter.
   *
   * @param repository Spring Data account repository
   */
  public JpaUserAccountRepository(UserAccountJpaRepository repository) {
    this.repository = repository;
  }

  /** {@inheritDoc} */
  @Override
  public boolean existsByUsername(String username) {
    return repository.existsByUsername(username);
  }

  /** {@inheritDoc} */
  @Override
  public boolean existsByNormalizedEmail(String normalizedEmail) {
    return repository.existsByNormalizedEmail(normalizedEmail);
  }

  /** {@inheritDoc} */
  @Override
  public Optional<UserAccount> findById(Long id) {
    return repository.findById(id).map(JpaUserAccountRepository::toDomain);
  }

  /** {@inheritDoc} */
  @Override
  public UserAccount save(UserAccount account) {
    try {
      return toDomain(repository.save(toPersistence(account)));
    } catch (DataIntegrityViolationException exception) {
      throw new ConflictException("Username or email is already registered.");
    }
  }

  private static UserAccountPO toPersistence(UserAccount account) {
    return UserAccountPO.create(
        account.id(),
        account.username(),
        account.email(),
        account.normalizedEmail(),
        account.passwordHash(),
        account.userType(),
        account.enabled());
  }

  private static UserAccount toDomain(UserAccountPO account) {
    return new UserAccount(
        account.getId(),
        account.getUsername(),
        account.getEmail(),
        account.getNormalizedEmail(),
        account.getPasswordHash(),
        account.getUserType(),
        account.isEnabled());
  }
}
