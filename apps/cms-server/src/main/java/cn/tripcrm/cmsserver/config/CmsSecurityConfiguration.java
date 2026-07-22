package cn.tripcrm.cmsserver.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;

/** Configures issuer-validated bearer JWT security for CMS APIs. */
@Configuration(proxyBeanMethods = false)
@EnableMethodSecurity
public class CmsSecurityConfiguration {

  /**
   * Requires authentication for all CMS endpoints and disables browser-only CSRF protection.
   *
   * @param http HTTP security builder
   * @return configured filter chain
   * @throws Exception if security cannot be configured
   */
  @Bean
  SecurityFilterChain cmsSecurityFilterChain(HttpSecurity http) throws Exception {
    JwtGrantedAuthoritiesConverter authorities = new JwtGrantedAuthoritiesConverter();
    authorities.setAuthoritiesClaimName("authorities");
    authorities.setAuthorityPrefix("");
    JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
    converter.setJwtGrantedAuthoritiesConverter(authorities);
    return http.csrf(csrf -> csrf.disable())
        .authorizeHttpRequests(requests -> requests.anyRequest().authenticated())
        .oauth2ResourceServer(
            resourceServer -> resourceServer.jwt(jwt -> jwt.jwtAuthenticationConverter(converter)))
        .build();
  }
}
