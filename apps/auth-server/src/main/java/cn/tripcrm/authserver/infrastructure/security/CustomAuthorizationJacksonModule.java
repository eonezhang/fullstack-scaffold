package cn.tripcrm.authserver.infrastructure.security;

import java.io.Serial;

import tools.jackson.databind.module.SimpleModule;

/** Registers auth-server-specific Jackson mixins used by persisted OAuth authorizations. */
class CustomAuthorizationJacksonModule extends SimpleModule {

  @Serial private static final long serialVersionUID = 1L;

  CustomAuthorizationJacksonModule() {
    super(CustomAuthorizationJacksonModule.class.getName());
    setMixInAnnotation(AuthenticatedUserPrincipal.class, AuthenticatedUserPrincipalMixin.class);
  }
}
