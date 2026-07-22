package cn.tripcrm.authserver.infrastructure.persistence;

import java.util.Optional;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import cn.tripcrm.authserver.domain.model.LoginUser;
import cn.tripcrm.authserver.domain.model.UserType;
import cn.tripcrm.authserver.domain.repository.LoginUserRepository;
import cn.tripcrm.authserver.infrastructure.assembler.LoginUserAssembler;
import cn.tripcrm.authserver.infrastructure.persistence.entity.UserAccountPO;
import cn.tripcrm.authserver.infrastructure.persistence.jpa.OrganizationMembershipJpaRepository;
import cn.tripcrm.authserver.infrastructure.persistence.jpa.SysadminPrivilegeJpaRepository;
import cn.tripcrm.authserver.infrastructure.persistence.jpa.UserAccountJpaRepository;

/** JPA adapter that resolves an account and only the privilege model for its exclusive type. */
@Repository
public class JpaLoginUserRepository implements LoginUserRepository {

  private final UserAccountJpaRepository users;
  private final SysadminPrivilegeJpaRepository sysadminPrivileges;
  private final OrganizationMembershipJpaRepository organizationPrivileges;
  private final LoginUserAssembler assembler;

  /**
   * Creates the JPA login repository.
   *
   * @param users user account persistence
   * @param sysadminPrivileges system administrator privilege persistence
   * @param organizationPrivileges organization privilege persistence
   * @param assembler persistence assembler
   */
  public JpaLoginUserRepository(
      UserAccountJpaRepository users,
      SysadminPrivilegeJpaRepository sysadminPrivileges,
      OrganizationMembershipJpaRepository organizationPrivileges,
      LoginUserAssembler assembler) {
    this.users = users;
    this.sysadminPrivileges = sysadminPrivileges;
    this.organizationPrivileges = organizationPrivileges;
    this.assembler = assembler;
  }

  /** {@inheritDoc} */
  @Override
  @Transactional(readOnly = true)
  public Optional<LoginUser> findByUsername(String username) {
    return users.findByUsername(username).map(this::resolvePrivileges);
  }

  private LoginUser resolvePrivileges(UserAccountPO user) {
    if (user.getUserType() == UserType.SYSADMIN) {
      return assembler.toSysadmin(user, sysadminPrivileges.findAllByUserId(user.getId()));
    }
    return assembler.toOrganizationUser(user, organizationPrivileges.findAllByUserId(user.getId()));
  }
}
