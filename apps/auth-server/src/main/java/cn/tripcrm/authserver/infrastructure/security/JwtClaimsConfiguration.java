package cn.tripcrm.authserver.infrastructure.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.server.authorization.token.JwtEncodingContext;
import org.springframework.security.oauth2.server.authorization.token.OAuth2TokenCustomizer;

/** Adds stable global account identity to issued JWTs. */
@Configuration(proxyBeanMethods = false)
public class JwtClaimsConfiguration {

  /**
   * Adds user ID, email, account type, and resolved authorities to JWT claims.
   *
   * @return JWT claim customizer
   */
  @Bean
  OAuth2TokenCustomizer<JwtEncodingContext> jwtTokenCustomizer() {
    return context -> {
      Object principal = context.getPrincipal().getPrincipal();
      if (principal instanceof AuthenticatedUserPrincipal user) {
        context.getClaims().claim("user_id", user.getUserId());
        context.getClaims().claim("email", user.getEmail());
        context.getClaims().claim("user_type", user.getUserType().name());
        context
            .getClaims()
            .claim(
                "authorities",
                user.getAuthorities().stream()
                    .map(GrantedAuthority::getAuthority)
                    .sorted()
                    .toList());
      }
    };
  }
}
