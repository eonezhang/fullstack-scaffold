package cn.tripcrm.authserver.config;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcOperations;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.oauth2.server.authorization.OAuth2AuthorizationServerConfigurer;
import org.springframework.security.oauth2.server.authorization.JdbcOAuth2AuthorizationConsentService;
import org.springframework.security.oauth2.server.authorization.OAuth2AuthorizationConsentService;
import org.springframework.security.oauth2.server.authorization.client.JdbcRegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.settings.AuthorizationServerSettings;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;
import org.springframework.security.web.util.matcher.MediaTypeRequestMatcher;

import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.proc.SecurityContext;

/** Configures the protocol endpoints and durable JDBC-backed OAuth state. */
@Configuration(proxyBeanMethods = false)
public class AuthorizationServerConfiguration {

  /**
   * Creates the high-priority filter chain for OAuth and OIDC protocol endpoints.
   *
   * @param http HTTP security builder
   * @return authorization server filter chain
   * @throws Exception if the security configuration cannot be built
   */
  @Bean
  @Order(1)
  SecurityFilterChain authorizationServerSecurityFilterChain(HttpSecurity http) throws Exception {
    http.oauth2AuthorizationServer(
        authorizationServer -> authorizationServer.oidc(Customizer.withDefaults()));
    OAuth2AuthorizationServerConfigurer authorizationServer =
        http.getConfigurer(OAuth2AuthorizationServerConfigurer.class);
    http.securityMatcher(authorizationServer.getEndpointsMatcher());
    http.authorizeHttpRequests(authorize -> authorize.anyRequest().authenticated());
    http.exceptionHandling(
        exceptions ->
            exceptions.defaultAuthenticationEntryPointFor(
                new LoginUrlAuthenticationEntryPoint("/login"),
                new MediaTypeRequestMatcher(MediaType.TEXT_HTML)));
    return http.build();
  }

  /**
   * Creates the regular browser security chain used by local and social login.
   *
   * @param http HTTP security builder
   * @return browser login filter chain
   * @throws Exception if the security configuration cannot be built
   */
  @Bean
  @Order(2)
  SecurityFilterChain defaultSecurityFilterChain(HttpSecurity http) throws Exception {
    return http.csrf(csrf -> csrf.ignoringRequestMatchers("/users/register"))
        .authorizeHttpRequests(
            authorize ->
                authorize
                    .requestMatchers("/.well-known/**")
                    .permitAll()
                    .requestMatchers("/login", "/oauth2/**", "/error", "/users/register")
                    .permitAll()
                    .anyRequest()
                    .authenticated())
        .formLogin(Customizer.withDefaults())
        .oauth2Login(Customizer.withDefaults())
        .build();
  }

  /**
   * Creates the JDBC repository for registered OAuth clients.
   *
   * @param jdbcOperations JDBC operations
   * @return registered client repository
   */
  @Bean
  RegisteredClientRepository registeredClientRepository(JdbcOperations jdbcOperations) {
    return new JdbcRegisteredClientRepository(jdbcOperations);
  }

  /**
   * Creates the JDBC consent service used by OIDC authorization consent screens.
   *
   * @param jdbcOperations JDBC operations
   * @param clients registered client repository
   * @return consent service
   */
  @Bean
  OAuth2AuthorizationConsentService authorizationConsentService(
      JdbcOperations jdbcOperations, RegisteredClientRepository clients) {
    return new JdbcOAuth2AuthorizationConsentService(jdbcOperations, clients);
  }

  /**
   * Creates the issuer settings used in discovery metadata and token claims.
   *
   * @return authorization server settings
   */
  @Bean
  AuthorizationServerSettings authorizationServerSettings(
      @Value("${AUTH_SERVER_ISSUER:http://localhost:9000}") String issuer) {
    return AuthorizationServerSettings.builder().issuer(issuer).build();
  }

  /**
   * Creates an RSA key source for signing JWTs.
   *
   * @return JWK source
   * @throws Exception if RSA key generation is unavailable
   */
  @Bean
  KeyPair authorizationServerKeyPair() throws Exception {
    KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
    generator.initialize(2048);
    return generator.generateKeyPair();
  }

  /**
   * Exposes the authorization server signing key as a JWK source.
   *
   * @param keyPair authorization server signing key pair
   * @return JWK source
   */
  @Bean
  JWKSource<SecurityContext> jwkSource(KeyPair keyPair) {
    RSAKey rsaKey =
        new RSAKey.Builder((RSAPublicKey) keyPair.getPublic())
            .privateKey((RSAPrivateKey) keyPair.getPrivate())
            .keyID(UUID.randomUUID().toString())
            .build();
    JWKSet jwkSet = new JWKSet(rsaKey);
    return (selector, context) -> selector.select(jwkSet);
  }

  /**
   * Creates the JWT decoder required by the OIDC user-info and ID-token endpoints.
   *
   * @param keyPair signing key pair
   * @return JWT decoder
   */
  @Bean
  org.springframework.security.oauth2.jwt.JwtDecoder jwtDecoder(KeyPair keyPair) {
    return org.springframework.security.oauth2.jwt.NimbusJwtDecoder.withPublicKey(
            (RSAPublicKey) keyPair.getPublic())
        .build();
  }
}
