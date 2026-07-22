package cn.tripcrm.authserver.infrastructure.security;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcOperations;
import org.springframework.security.jackson.SecurityJacksonModules;
import org.springframework.security.oauth2.server.authorization.JdbcOAuth2AuthorizationService;
import org.springframework.security.oauth2.server.authorization.OAuth2AuthorizationService;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.jackson.OAuth2AuthorizationServerJacksonModule;

import tools.jackson.databind.JacksonModule;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.jsontype.BasicPolymorphicTypeValidator;

/** Configures durable OAuth authorization serialization for custom auth-server principals. */
@Configuration(proxyBeanMethods = false)
class OAuth2AuthorizationServiceConfiguration {

  /**
   * Creates the JDBC authorization service, which preserves refresh and revocation state.
   *
   * @param jdbcOperations JDBC operations
   * @param clients registered client repository
   * @return authorization service
   */
  @Bean
  OAuth2AuthorizationService authorizationService(
      JdbcOperations jdbcOperations, RegisteredClientRepository clients) {
    JsonMapper jsonMapper = authorizationJsonMapper();
    JdbcOAuth2AuthorizationService service =
        new JdbcOAuth2AuthorizationService(jdbcOperations, clients);
    service.setAuthorizationRowMapper(
        new JdbcOAuth2AuthorizationService.JsonMapperOAuth2AuthorizationRowMapper(
            clients, jsonMapper));
    service.setAuthorizationParametersMapper(
        new JdbcOAuth2AuthorizationService.JsonMapperOAuth2AuthorizationParametersMapper(
            jsonMapper));
    return service;
  }

  static JsonMapper authorizationJsonMapper() {
    JsonMapper.Builder jsonMapperBuilder = JsonMapper.builder();
    ClassLoader classLoader = JdbcOAuth2AuthorizationService.class.getClassLoader();
    BasicPolymorphicTypeValidator.Builder validator =
        BasicPolymorphicTypeValidator.builder()
            .allowIfSubType(AuthenticatedUserPrincipal.class)
            .allowIfSubType(Long.class)
            .allowIfSubType("java.util.ImmutableCollections");
    List<JacksonModule> securityModules = SecurityJacksonModules.getModules(classLoader, validator);
    jsonMapperBuilder.addModules(securityModules);
    jsonMapperBuilder.addModule(new OAuth2AuthorizationServerJacksonModule());
    jsonMapperBuilder.addModule(new CustomAuthorizationJacksonModule());
    return jsonMapperBuilder.build();
  }
}
