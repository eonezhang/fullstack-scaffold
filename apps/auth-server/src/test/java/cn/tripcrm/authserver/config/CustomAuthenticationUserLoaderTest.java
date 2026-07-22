package cn.tripcrm.authserver.config;

import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.UserDetails;

import cn.tripcrm.authserver.application.service.AuthenticationUserLoader;
import cn.tripcrm.authserver.domain.model.LoginUser;
import cn.tripcrm.authserver.domain.model.UserType;
import cn.tripcrm.authserver.infrastructure.assembler.SpringUserDetailsAssembler;

import static org.assertj.core.api.Assertions.assertThat;

/** Verifies that a custom user loader drives Spring Security user resolution. */
class CustomAuthenticationUserLoaderTest {

  @Test
  void adaptsCustomLoaderToSpringSecurity() {
    AuthenticationUserLoader loader =
        username ->
            Optional.of(
                new LoginUser(
                    7L,
                    username,
                    "external@example.com",
                    "{noop}custom-password",
                    UserType.SYSADMIN,
                    true,
                    Set.of("ROLE_CUSTOM")));

    UserDetails details =
        new AuthenticationConfiguration()
            .userDetailsService(loader, new SpringUserDetailsAssembler())
            .loadUserByUsername("external-user");

    assertThat(details.getUsername()).as("custom username").isEqualTo("external-user");
    assertThat(details.getAuthorities())
        .as("custom authorities")
        .extracting(Object::toString)
        .containsExactly("ROLE_CUSTOM");
  }
}
