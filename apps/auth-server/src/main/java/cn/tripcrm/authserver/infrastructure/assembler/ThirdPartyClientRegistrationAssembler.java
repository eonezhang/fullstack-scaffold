package cn.tripcrm.authserver.infrastructure.assembler;

import java.util.Arrays;
import java.util.List;

import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import cn.tripcrm.authserver.infrastructure.persistence.entity.ThirdPartyLoginPO;

/** Converts persisted provider settings into Spring Security client registrations. */
@Component
public class ThirdPartyClientRegistrationAssembler {

  /**
   * Converts one enabled database record to a client registration.
   *
   * @param provider persisted provider settings
   * @return Spring Security client registration
   */
  public ClientRegistration toClientRegistration(ThirdPartyLoginPO provider) {
    List<String> scopes =
        Arrays.stream(provider.getScopes().split("[,\\s]+")).filter(StringUtils::hasText).toList();
    ClientRegistration.Builder builder =
        ClientRegistration.withRegistrationId(provider.getRegistrationId())
            .clientId(provider.getClientId())
            .clientSecret(provider.getClientSecret())
            .clientName(provider.getClientName())
            .clientAuthenticationMethod(
                new ClientAuthenticationMethod(provider.getClientAuthenticationMethod()))
            .authorizationGrantType(
                new AuthorizationGrantType(provider.getAuthorizationGrantType()))
            .redirectUri(provider.getRedirectUri())
            .scope(scopes)
            .authorizationUri(provider.getAuthorizationUri())
            .tokenUri(provider.getTokenUri());
    if (StringUtils.hasText(provider.getUserInfoUri())) {
      builder.userInfoUri(provider.getUserInfoUri());
    }
    if (StringUtils.hasText(provider.getUserNameAttribute())) {
      builder.userNameAttributeName(provider.getUserNameAttribute());
    }
    if (StringUtils.hasText(provider.getJwkSetUri())) {
      builder.jwkSetUri(provider.getJwkSetUri());
    }
    if (StringUtils.hasText(provider.getIssuerUri())) {
      builder.issuerUri(provider.getIssuerUri());
    }
    return builder.build();
  }
}
