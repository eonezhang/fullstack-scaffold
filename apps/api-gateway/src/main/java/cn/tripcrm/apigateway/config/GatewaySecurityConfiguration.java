package cn.tripcrm.apigateway.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.security.web.server.csrf.CookieServerCsrfTokenRepository;
import org.springframework.security.web.server.csrf.CsrfToken;
import org.springframework.security.web.server.csrf.CsrfWebFilter;
import org.springframework.security.web.server.csrf.ServerCsrfTokenRequestAttributeHandler;
import org.springframework.security.web.server.util.matcher.AndServerWebExchangeMatcher;
import org.springframework.security.web.server.util.matcher.NegatedServerWebExchangeMatcher;
import org.springframework.security.web.server.util.matcher.ServerWebExchangeMatcher;
import org.springframework.security.web.server.util.matcher.ServerWebExchangeMatchers;
import org.springframework.web.server.WebFilter;

/** Configures reactive browser authentication and SPA CSRF protection. */
@Configuration(proxyBeanMethods = false)
public class GatewaySecurityConfiguration {

  private static final String LOGIN_PATH = "/login/**";
  private static final String OAUTH2_PATH = "/oauth2/**";
  private static final String USER_REGISTRATION_PATH = "/users/register";
  private static final ServerWebExchangeMatcher CSRF_PROTECTION_MATCHER =
      new AndServerWebExchangeMatcher(
          CsrfWebFilter.DEFAULT_CSRF_MATCHER,
          new NegatedServerWebExchangeMatcher(
              ServerWebExchangeMatchers.pathMatchers(HttpMethod.POST, USER_REGISTRATION_PATH)));

  /**
   * Creates the reactive security filter chain for the gateway.
   *
   * @param http reactive HTTP security builder
   * @return configured reactive security filter chain
   */
  @Bean
  SecurityWebFilterChain gatewaySecurityWebFilterChain(ServerHttpSecurity http) {
    return http.authorizeExchange(
            exchanges ->
                exchanges
                    .pathMatchers(OAUTH2_PATH, LOGIN_PATH, USER_REGISTRATION_PATH)
                    .permitAll()
                    .anyExchange()
                    .authenticated())
        .oauth2Login(Customizer.withDefaults())
        .csrf(
            csrf ->
                csrf.csrfTokenRepository(CookieServerCsrfTokenRepository.withHttpOnlyFalse())
                    .csrfTokenRequestHandler(new ServerCsrfTokenRequestAttributeHandler())
                    // Registration occurs before a gateway login session can supply a CSRF token.
                    .requireCsrfProtectionMatcher(CSRF_PROTECTION_MATCHER))
        .build();
  }

  /**
   * Forces the SPA CSRF token cookie to be generated on requests that pass through the security
   * chain.
   *
   * @return filter that subscribes to the current CSRF token
   */
  @Bean
  WebFilter csrfTokenCookieFilter() {
    return (exchange, chain) -> {
      reactor.core.publisher.Mono<CsrfToken> csrfToken =
          exchange.getAttribute(CsrfToken.class.getName());
      return csrfToken == null ? chain.filter(exchange) : csrfToken.then(chain.filter(exchange));
    };
  }

  static ServerWebExchangeMatcher csrfProtectionMatcher() {
    return CSRF_PROTECTION_MATCHER;
  }
}
