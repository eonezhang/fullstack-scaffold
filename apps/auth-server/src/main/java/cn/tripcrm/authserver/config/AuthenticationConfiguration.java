package cn.tripcrm.authserver.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.security.oauth2.core.oidc.OidcScopes;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.settings.ClientSettings;
import org.springframework.security.oauth2.server.authorization.settings.TokenSettings;

import cn.tripcrm.authserver.application.service.AuthenticationUserLoader;
import cn.tripcrm.authserver.application.service.DatabaseAuthenticationUserLoader;
import cn.tripcrm.authserver.domain.repository.LoginUserRepository;
import cn.tripcrm.authserver.infrastructure.assembler.SpringUserDetailsAssembler;

/** Configures local credentials and the development API gateway client. */
@Configuration(proxyBeanMethods = false)
public class AuthenticationConfiguration {

  /**
   * Creates the password encoder used by local users and registered client secrets.
   *
   * @return delegating password encoder
   */
  @Bean
  PasswordEncoder passwordEncoder() {
    return PasswordEncoderFactories.createDelegatingPasswordEncoder();
  }

  /**
   * Creates the default database loader when an application has not supplied a custom loader.
   *
   * @param users local login repository
   * @return database-backed authentication loader
   */
  @Bean
  @ConditionalOnMissingBean(AuthenticationUserLoader.class)
  AuthenticationUserLoader authenticationUserLoader(LoginUserRepository users) {
    return new DatabaseAuthenticationUserLoader(users);
  }

  /**
   * Adapts the customizable authentication loader to Spring Security.
   *
   * @param loader customizable authentication user loader
   * @param assembler Spring Security user details assembler
   * @return user details service used by form login
   */
  @Bean
  UserDetailsService userDetailsService(
      AuthenticationUserLoader loader, SpringUserDetailsAssembler assembler) {
    return username ->
        loader
            .loadByUsername(username)
            .map(assembler::toUserDetails)
            .orElseThrow(() -> new UsernameNotFoundException("Unknown username: " + username));
  }

  /**
   * Ensures the standard test client exists without storing its secret in plaintext.
   *
   * @param repository registered client repository
   * @param passwordEncoder password encoder
   * @return startup initializer
   */
  @Bean
  CommandLineRunner testClientRegistration(
      RegisteredClientRepository repository, PasswordEncoder passwordEncoder) {
    return args -> {
      if (repository.findByClientId("apigateway") == null) {
        repository.save(
            RegisteredClient.withId("apigateway")
                .clientId("apigateway")
                .clientSecret(passwordEncoder.encode("apisecret"))
                .clientName("API Gateway")
                .clientAuthenticationMethod(ClientAuthenticationMethod.CLIENT_SECRET_BASIC)
                .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
                .authorizationGrantType(AuthorizationGrantType.REFRESH_TOKEN)
                .redirectUri("http://localhost:8080/login/oauth2/code/sas")
                .postLogoutRedirectUri("http://localhost:8080/")
                .scope(OidcScopes.OPENID)
                .scope(OidcScopes.PROFILE)
                .clientSettings(ClientSettings.builder().requireAuthorizationConsent(false).build())
                .tokenSettings(TokenSettings.builder().reuseRefreshTokens(false).build())
                .build());
      }
    };
  }
}
