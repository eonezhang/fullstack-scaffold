package cn.tripcrm.authserver.domain.model;

import java.util.Locale;

/** Framework-free global user account. */
public record UserAccount(
    Long id,
    String username,
    String email,
    String normalizedEmail,
    String passwordHash,
    UserType userType,
    boolean enabled) {

  /**
   * Creates an enabled organization user.
   *
   * @param id application-generated user identifier
   * @param username unique login name
   * @param email user email
   * @param passwordHash encoded password
   * @return new organization user account
   */
  public static UserAccount register(Long id, String username, String email, String passwordHash) {
    String trimmedEmail = email.trim();
    return new UserAccount(
        id,
        username.trim(),
        trimmedEmail,
        trimmedEmail.toLowerCase(Locale.ROOT),
        passwordHash,
        UserType.ORGANIZATION_USER,
        true);
  }
}
