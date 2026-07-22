package cn.tripcrm.authserver.domain.repository;

import java.util.Optional;

import cn.tripcrm.authserver.domain.model.UserAccount;

/** Persistence port for global user accounts. */
public interface UserAccountRepository {

  /**
   * Checks whether a username is already registered.
   *
   * @param username exact username
   * @return true when the username exists
   */
  boolean existsByUsername(String username);

  /**
   * Checks whether a normalized email is already registered.
   *
   * @param normalizedEmail lowercase normalized email
   * @return true when the email exists
   */
  boolean existsByNormalizedEmail(String normalizedEmail);

  /**
   * Finds an account by identifier.
   *
   * @param id user identifier
   * @return matching account, if present
   */
  Optional<UserAccount> findById(Long id);

  /**
   * Saves an account.
   *
   * @param account account to persist
   * @return persisted account
   */
  UserAccount save(UserAccount account);
}
