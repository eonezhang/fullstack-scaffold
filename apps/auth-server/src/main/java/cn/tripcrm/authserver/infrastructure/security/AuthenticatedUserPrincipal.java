package cn.tripcrm.authserver.infrastructure.security;

import java.io.Serial;
import java.io.Serializable;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import cn.tripcrm.authserver.domain.model.LoginUser;
import cn.tripcrm.authserver.domain.model.UserType;

/** Spring Security principal preserving stable account identity and email. */
public final class AuthenticatedUserPrincipal implements UserDetails, Serializable {

  @Serial private static final long serialVersionUID = 1L;

  private final Long userId;
  private final String username;
  private final String email;
  private final String password;
  private final UserType userType;
  private final boolean enabled;
  private final String[] authorities;

  /**
   * Creates a principal from the domain identity.
   *
   * @param user resolved login identity
   */
  public AuthenticatedUserPrincipal(LoginUser user) {
    userId = user.id();
    username = user.username();
    email = user.email();
    password = user.passwordHash();
    userType = user.userType();
    enabled = user.enabled();
    authorities = user.authorities().toArray(String[]::new);
  }

  AuthenticatedUserPrincipal(
      Long userId,
      String username,
      String email,
      String password,
      UserType userType,
      boolean enabled,
      Collection<? extends GrantedAuthority> authorities) {
    this.userId = userId;
    this.username = username;
    this.email = email;
    this.password = password;
    this.userType = userType;
    this.enabled = enabled;
    Collection<? extends GrantedAuthority> resolvedAuthorities =
        authorities == null ? List.of() : authorities;
    this.authorities =
        resolvedAuthorities.stream().map(GrantedAuthority::getAuthority).toArray(String[]::new);
  }

  /**
   * @return stable global user identifier
   */
  public Long getUserId() {
    return userId;
  }

  /**
   * @return account email
   */
  public String getEmail() {
    return email;
  }

  /**
   * @return exclusive account type
   */
  public UserType getUserType() {
    return userType;
  }

  /** {@inheritDoc} */
  @Override
  public Collection<? extends GrantedAuthority> getAuthorities() {
    return Arrays.stream(authorities)
        .map(SimpleGrantedAuthority::new)
        .collect(
            java.util.stream.Collectors.collectingAndThen(
                java.util.stream.Collectors.toCollection(LinkedHashSet::new),
                Collections::unmodifiableSet));
  }

  /** {@inheritDoc} */
  @Override
  public String getPassword() {
    return password;
  }

  /** {@inheritDoc} */
  @Override
  public String getUsername() {
    return username;
  }

  /** {@inheritDoc} */
  @Override
  public boolean isEnabled() {
    return enabled;
  }
}
