package cn.tripcrm.authserver.infrastructure.security;

import java.util.Collection;

import org.springframework.security.core.GrantedAuthority;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import cn.tripcrm.authserver.domain.model.UserType;

/** Jackson mixin that rebuilds the custom principal from OAuth authorization JSON. */
@JsonIgnoreProperties(ignoreUnknown = true)
abstract class AuthenticatedUserPrincipalMixin {

  @JsonCreator
  AuthenticatedUserPrincipalMixin(
      @JsonProperty("userId") Long userId,
      @JsonProperty("username") String username,
      @JsonProperty("email") String email,
      @JsonProperty("password") String password,
      @JsonProperty("userType") UserType userType,
      @JsonProperty("enabled") boolean enabled,
      @JsonProperty("authorities") Collection<? extends GrantedAuthority> authorities) {}
}
