package cn.tripcrm.authserver.infrastructure.persistence.jpa;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import cn.tripcrm.authserver.infrastructure.persistence.entity.UserAccountPO;

/** Provides indexed persistence access to local user accounts. */
public interface UserAccountJpaRepository extends JpaRepository<UserAccountPO, Long> {

  /**
   * Finds an account by its exact unique username.
   *
   * @param username exact username
   * @return matching account, or empty when absent
   */
  Optional<UserAccountPO> findByUsername(String username);

  /**
   * Checks exact username uniqueness.
   *
   * @param username exact username
   * @return true when present
   */
  boolean existsByUsername(String username);

  /**
   * Checks normalized email uniqueness.
   *
   * @param normalizedEmail lowercase email
   * @return true when present
   */
  boolean existsByNormalizedEmail(String normalizedEmail);
}
