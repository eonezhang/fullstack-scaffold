package cn.tripcrm.authserver.infrastructure.assembler;

import java.util.List;

import org.junit.jupiter.api.Test;

import cn.tripcrm.authserver.domain.model.LoginUser;
import cn.tripcrm.authserver.domain.model.OrganizationRole;
import cn.tripcrm.authserver.domain.model.UserType;
import cn.tripcrm.authserver.infrastructure.persistence.entity.OrganizationMembershipPO;
import cn.tripcrm.authserver.infrastructure.persistence.entity.SysadminPrivilegePO;
import cn.tripcrm.authserver.infrastructure.persistence.entity.UserAccountPO;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/** Verifies authority encoding for both exclusive user types. */
class LoginUserAssemblerTest {

  private static final Long USER_ID = 42L;

  @Test
  void assemblesGlobalSysadminAuthorities() {
    UserAccountPO user = user(UserType.SYSADMIN);
    SysadminPrivilegePO privilege = mock(SysadminPrivilegePO.class);
    when(privilege.getPrivilege()).thenReturn("USER_MANAGE");

    LoginUser result = new LoginUserAssembler().toSysadmin(user, List.of(privilege));

    assertThat(result.authorities())
        .as("system administrator authorities")
        .containsExactlyInAnyOrder("ROLE_SYSADMIN", "SYSADMIN_USER_MANAGE");
  }

  @Test
  void assemblesPrivilegesForMultipleOrganizations() {
    UserAccountPO user = user(UserType.ORGANIZATION_USER);
    OrganizationMembershipPO first = organizationMembership(1001L, OrganizationRole.ADMIN);
    OrganizationMembershipPO second = organizationMembership(1002L, OrganizationRole.MEMBER);

    LoginUser result = new LoginUserAssembler().toOrganizationUser(user, List.of(first, second));

    assertThat(result.authorities())
        .as("organization-scoped authorities")
        .containsExactlyInAnyOrder("ROLE_ORGANIZATION_USER", "ORG_1001_ADMIN", "ORG_1002_MEMBER");
  }

  private UserAccountPO user(UserType type) {
    UserAccountPO user = mock(UserAccountPO.class);
    when(user.getId()).thenReturn(USER_ID);
    when(user.getUsername()).thenReturn("sample-user");
    when(user.getEmail()).thenReturn("sample@example.com");
    when(user.getPasswordHash()).thenReturn("{noop}password");
    when(user.getUserType()).thenReturn(type);
    when(user.isEnabled()).thenReturn(true);
    return user;
  }

  private OrganizationMembershipPO organizationMembership(
      Long organizationId, OrganizationRole role) {
    OrganizationMembershipPO privilege = mock(OrganizationMembershipPO.class);
    when(privilege.getOrganizationId()).thenReturn(organizationId);
    when(privilege.getRole()).thenReturn(role);
    return privilege;
  }
}
