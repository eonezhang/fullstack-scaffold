package cn.tripcrm.authserver.infrastructure.assembler;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import cn.tripcrm.authserver.domain.model.LoginUser;
import cn.tripcrm.authserver.infrastructure.security.AuthenticatedUserPrincipal;

/** Converts a framework-free login identity into Spring Security user details. */
@Component
public class SpringUserDetailsAssembler {

  /**
   * Converts a login identity into Spring Security's authentication representation.
   *
   * @param user login identity
   * @return Spring Security user details
   */
  public UserDetails toUserDetails(LoginUser user) {
    return new AuthenticatedUserPrincipal(user);
  }
}
