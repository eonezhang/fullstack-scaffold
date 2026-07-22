package cn.tripcrm.authserver.domain.repository;

/** Password hashing port. */
public interface PasswordHashingGateway {

  /**
   * Encodes a raw password.
   *
   * @param rawPassword raw password
   * @return durable encoded password
   */
  String hash(String rawPassword);
}
