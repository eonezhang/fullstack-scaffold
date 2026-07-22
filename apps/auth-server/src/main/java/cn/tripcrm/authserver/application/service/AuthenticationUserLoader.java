package cn.tripcrm.authserver.application.service;

import java.util.Optional;

import cn.tripcrm.authserver.domain.model.LoginUser;

/** Spring extension point for resolving a local login identity in a customized way. */
@FunctionalInterface
public interface AuthenticationUserLoader {

  /**
   * Loads the identity used for username and password authentication.
   *
   * @param username submitted username
   * @return resolved identity, or empty when the username is unknown
   */
  Optional<LoginUser> loadByUsername(String username);
}
