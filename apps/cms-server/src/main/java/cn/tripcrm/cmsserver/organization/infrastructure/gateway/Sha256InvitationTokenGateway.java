package cn.tripcrm.cmsserver.organization.infrastructure.gateway;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HexFormat;

import org.springframework.stereotype.Component;

import cn.tripcrm.cmsserver.organization.domain.model.InvitationToken;
import cn.tripcrm.cmsserver.organization.domain.repository.InvitationTokenGateway;

/** SHA-256 invitation token adapter that never persists raw secrets. */
@Component
public class Sha256InvitationTokenGateway implements InvitationTokenGateway {

  private static final SecureRandom SECURE_RANDOM = new SecureRandom();

  /** {@inheritDoc} */
  @Override
  public InvitationToken issue() {
    byte[] bytes = new byte[32];
    SECURE_RANDOM.nextBytes(bytes);
    String rawToken = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    return new InvitationToken(rawToken, hash(rawToken));
  }

  /** {@inheritDoc} */
  @Override
  public String hash(String rawToken) {
    try {
      MessageDigest digest = MessageDigest.getInstance("SHA-256");
      return HexFormat.of().formatHex(digest.digest(rawToken.getBytes(StandardCharsets.UTF_8)));
    } catch (NoSuchAlgorithmException exception) {
      throw new IllegalStateException("SHA-256 must be available.", exception);
    }
  }
}
