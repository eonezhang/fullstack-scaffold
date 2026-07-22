package cn.tripcrm.authserver.application.service;

import java.util.Optional;

import cn.tripcrm.authserver.domain.model.LoginUser;
import cn.tripcrm.authserver.domain.repository.LoginUserRepository;

/** Default authentication user loader backed by the local user repository. */
public final class DatabaseAuthenticationUserLoader implements AuthenticationUserLoader {

  private final LoginUserRepository users;

  /**
   * Creates a database-backed loader.
   *
   * @param users local user repository
   */
  public DatabaseAuthenticationUserLoader(LoginUserRepository users) {
    this.users = users;
  }

  /** {@inheritDoc} */
  @Override
  public Optional<LoginUser> loadByUsername(String username) {
    return users.findByUsername(username);
  }
}
