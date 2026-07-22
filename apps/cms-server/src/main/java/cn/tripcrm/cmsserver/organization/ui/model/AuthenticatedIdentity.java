package cn.tripcrm.cmsserver.organization.ui.model;

import org.springframework.security.oauth2.jwt.Jwt;

import cn.tripcrm.common.exception.BadRequestException;

/** Stable global identity extracted from issuer-validated JWT claims. */
public record AuthenticatedIdentity(Long userId, String email) {

  /**
   * Extracts required identity claims.
   *
   * @param jwt validated bearer token
   * @return authenticated identity
   */
  public static AuthenticatedIdentity from(Jwt jwt) {
    Object userIdClaim = jwt.getClaim("user_id");
    String email = jwt.getClaimAsString("email");
    if (!(userIdClaim instanceof Number number) || email == null || email.isBlank()) {
      throw new BadRequestException("JWT is missing user_id or email identity claims.");
    }
    return new AuthenticatedIdentity(number.longValue(), email);
  }
}
