package cn.tripcrm.authserver.domain.model;

import java.util.Set;

/** Immutable local login identity and its resolved authorities. */
public record LoginUser(
    Long id,
    String username,
    String email,
    String passwordHash,
    UserType userType,
    boolean enabled,
    Set<String> authorities) {

  /** Defensively copies resolved authorities. */
  public LoginUser {
    authorities = Set.copyOf(authorities);
  }

  /**
   * Returns an immutable authority set.
   *
   * @return immutable authorities
   */
  @Override
  public Set<String> authorities() {
    return Set.copyOf(authorities);
  }
}
