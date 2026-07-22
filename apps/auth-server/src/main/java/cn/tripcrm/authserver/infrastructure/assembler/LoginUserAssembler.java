package cn.tripcrm.authserver.infrastructure.assembler;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

import org.springframework.stereotype.Component;

import cn.tripcrm.authserver.domain.model.LoginUser;
import cn.tripcrm.authserver.infrastructure.persistence.entity.OrganizationMembershipPO;
import cn.tripcrm.authserver.infrastructure.persistence.entity.SysadminPrivilegePO;
import cn.tripcrm.authserver.infrastructure.persistence.entity.UserAccountPO;

/** Converts persistence records into framework-free login identities. */
@Component
public class LoginUserAssembler {

  private static final String ORGANIZATION_AUTHORITY_PREFIX = "ORG_";
  private static final String SYSADMIN_AUTHORITY_PREFIX = "SYSADMIN_";

  /**
   * Builds a system administrator login identity.
   *
   * @param user user account
   * @param privileges global privilege grants
   * @return login identity
   */
  public LoginUser toSysadmin(UserAccountPO user, Collection<SysadminPrivilegePO> privileges) {
    Set<String> authorities = new HashSet<>();
    authorities.add("ROLE_SYSADMIN");
    privileges.forEach(
        privilege -> authorities.add(SYSADMIN_AUTHORITY_PREFIX + privilege.getPrivilege()));
    return toLoginUser(user, authorities);
  }

  /**
   * Builds an organization-user login identity.
   *
   * @param user user account
   * @param privileges organization privilege grants
   * @return login identity
   */
  public LoginUser toOrganizationUser(
      UserAccountPO user, Collection<OrganizationMembershipPO> privileges) {
    Set<String> authorities = new HashSet<>();
    authorities.add("ROLE_ORGANIZATION_USER");
    privileges.forEach(
        privilege ->
            authorities.add(
                ORGANIZATION_AUTHORITY_PREFIX
                    + privilege.getOrganizationId()
                    + '_'
                    + privilege.getRole().name()));
    return toLoginUser(user, authorities);
  }

  private LoginUser toLoginUser(UserAccountPO user, Set<String> authorities) {
    return new LoginUser(
        user.getId(),
        user.getUsername(),
        user.getEmail(),
        user.getPasswordHash(),
        user.getUserType(),
        user.isEnabled(),
        authorities);
  }
}
