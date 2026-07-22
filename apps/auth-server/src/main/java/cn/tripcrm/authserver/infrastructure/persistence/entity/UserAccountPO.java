package cn.tripcrm.authserver.infrastructure.persistence.entity;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import cn.tripcrm.authserver.domain.model.UserType;
import cn.tripcrm.common.jpa.SnowflakeId;

/** Persistence representation of a local username and password account. */
@Entity
@Table(name = "users")
public class UserAccountPO {

  @Id @SnowflakeId private Long id;

  @Column(nullable = false, unique = true)
  private String username;

  @Column(nullable = false, unique = true)
  private String email;

  @Column(name = "normalized_email", nullable = false, unique = true)
  private String normalizedEmail;

  @Column(name = "password_hash", nullable = false)
  private String passwordHash;

  @Enumerated(EnumType.STRING)
  @Column(name = "user_type", nullable = false)
  private UserType userType;

  @Column(nullable = false)
  private boolean enabled;

  @Version private Long version;

  @Column(name = "created_at", nullable = false)
  private Instant createdAt;

  @Column(name = "created_by", nullable = false)
  private Long createdBy;

  @Column(name = "updated_at", nullable = false)
  private Instant updatedAt;

  @Column(name = "updated_by", nullable = false)
  private Long updatedBy;

  protected UserAccountPO() {}

  /**
   * Creates a persistence account from explicit values.
   *
   * @param id account identifier
   * @param username login name
   * @param email display email
   * @param normalizedEmail normalized email
   * @param passwordHash encoded password
   * @param userType account type
   * @param enabled enabled state
   * @return new persistence account
   */
  public static UserAccountPO create(
      Long id,
      String username,
      String email,
      String normalizedEmail,
      String passwordHash,
      UserType userType,
      boolean enabled) {
    UserAccountPO account = new UserAccountPO();
    Instant now = Instant.now();
    account.id = id;
    account.username = username;
    account.email = email;
    account.normalizedEmail = normalizedEmail;
    account.passwordHash = passwordHash;
    account.userType = userType;
    account.enabled = enabled;
    account.createdAt = now;
    account.createdBy = id;
    account.updatedAt = now;
    account.updatedBy = id;
    return account;
  }

  /**
   * @return application-generated identifier
   */
  public Long getId() {
    return id;
  }

  /**
   * @return exact login username
   */
  public String getUsername() {
    return username;
  }

  /**
   * @return account email
   */
  public String getEmail() {
    return email;
  }

  /**
   * @return lowercase normalized email
   */
  public String getNormalizedEmail() {
    return normalizedEmail;
  }

  /**
   * @return encoded password
   */
  public String getPasswordHash() {
    return passwordHash;
  }

  /**
   * @return exclusive user type
   */
  public UserType getUserType() {
    return userType;
  }

  /**
   * @return whether login is enabled
   */
  public boolean isEnabled() {
    return enabled;
  }
}
