package cn.tripcrm.authserver.infrastructure.persistence;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import cn.tripcrm.authserver.domain.model.LoginUser;
import cn.tripcrm.authserver.domain.model.UserType;
import cn.tripcrm.authserver.infrastructure.assembler.LoginUserAssembler;
import cn.tripcrm.authserver.infrastructure.persistence.entity.OrganizationMembershipPO;
import cn.tripcrm.authserver.infrastructure.persistence.entity.SysadminPrivilegePO;
import cn.tripcrm.authserver.infrastructure.persistence.entity.UserAccountPO;
import cn.tripcrm.authserver.infrastructure.persistence.jpa.OrganizationMembershipJpaRepository;
import cn.tripcrm.authserver.infrastructure.persistence.jpa.SysadminPrivilegeJpaRepository;
import cn.tripcrm.authserver.infrastructure.persistence.jpa.UserAccountJpaRepository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Verifies exclusive privilege resolution for each local user type. */
class JpaLoginUserRepositoryTest {

  private static final Long USER_ID = 42L;
  private static final String USERNAME = "sample-user";

  private UserAccountJpaRepository users;
  private SysadminPrivilegeJpaRepository sysadminPrivileges;
  private OrganizationMembershipJpaRepository organizationPrivileges;
  private LoginUserAssembler assembler;
  private JpaLoginUserRepository repository;

  @BeforeEach
  void setUp() {
    users = mock(UserAccountJpaRepository.class);
    sysadminPrivileges = mock(SysadminPrivilegeJpaRepository.class);
    organizationPrivileges = mock(OrganizationMembershipJpaRepository.class);
    assembler = mock(LoginUserAssembler.class);
    repository =
        new JpaLoginUserRepository(users, sysadminPrivileges, organizationPrivileges, assembler);
  }

  @Test
  void loadsOnlySysadminPrivilegesForSysadmin() {
    UserAccountPO user = user(UserType.SYSADMIN);
    List<SysadminPrivilegePO> privileges = List.of(mock(SysadminPrivilegePO.class));
    LoginUser expected = loginUser(UserType.SYSADMIN);
    when(users.findByUsername(USERNAME)).thenReturn(Optional.of(user));
    when(sysadminPrivileges.findAllByUserId(USER_ID)).thenReturn(privileges);
    when(assembler.toSysadmin(user, privileges)).thenReturn(expected);

    Optional<LoginUser> result = repository.findByUsername(USERNAME);

    assertThat(result).as("resolved system administrator").contains(expected);
    verify(organizationPrivileges, never()).findAllByUserId(USER_ID);
  }

  @Test
  void loadsOnlyOrganizationPrivilegesForOrganizationUser() {
    UserAccountPO user = user(UserType.ORGANIZATION_USER);
    List<OrganizationMembershipPO> privileges = List.of(mock(OrganizationMembershipPO.class));
    LoginUser expected = loginUser(UserType.ORGANIZATION_USER);
    when(users.findByUsername(USERNAME)).thenReturn(Optional.of(user));
    when(organizationPrivileges.findAllByUserId(USER_ID)).thenReturn(privileges);
    when(assembler.toOrganizationUser(user, privileges)).thenReturn(expected);

    Optional<LoginUser> result = repository.findByUsername(USERNAME);

    assertThat(result).as("resolved organization user").contains(expected);
    verify(sysadminPrivileges, never()).findAllByUserId(USER_ID);
  }

  private UserAccountPO user(UserType type) {
    UserAccountPO user = mock(UserAccountPO.class);
    when(user.getId()).thenReturn(USER_ID);
    when(user.getUserType()).thenReturn(type);
    return user;
  }

  private LoginUser loginUser(UserType type) {
    return new LoginUser(
        USER_ID, USERNAME, "sample@example.com", "{noop}password", type, true, java.util.Set.of());
  }
}
