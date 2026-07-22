package cn.tripcrm.authserver.domain.repository;

import java.util.Optional;

import cn.tripcrm.authserver.domain.model.LoginUser;

/** Loads local login identities without exposing persistence details. */
public interface LoginUserRepository {

  /**
   * Finds a local login identity by its exact username.
   *
   * @param username exact username
   * @return matching identity, or empty when absent
   */
  Optional<LoginUser> findByUsername(String username);
}
