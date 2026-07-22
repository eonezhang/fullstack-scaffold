package cn.tripcrm.authserver.infrastructure.gateway;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import cn.tripcrm.authserver.domain.repository.PasswordHashingGateway;

/** Spring Security password-hashing adapter. */
@Component
public class SpringPasswordHashingGateway implements PasswordHashingGateway {

  private final PasswordEncoder encoder;

  /**
   * Creates the password adapter.
   *
   * @param encoder configured password encoder
   */
  public SpringPasswordHashingGateway(PasswordEncoder encoder) {
    this.encoder = encoder;
  }

  /** {@inheritDoc} */
  @Override
  public String hash(String rawPassword) {
    return encoder.encode(rawPassword);
  }
}
