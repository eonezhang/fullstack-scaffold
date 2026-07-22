package cn.tripcrm.authserver.application.service;

import java.util.Locale;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cn.tripcrm.authserver.application.dto.RegisterUserCommand;
import cn.tripcrm.authserver.application.dto.RegisteredUserView;
import cn.tripcrm.authserver.domain.model.UserAccount;
import cn.tripcrm.authserver.domain.repository.PasswordHashingGateway;
import cn.tripcrm.authserver.domain.repository.UserAccountRepository;
import cn.tripcrm.common.exception.ConflictException;
import cn.tripcrm.common.id.SnowflakeIdGenerator;

/** Registers enabled global organization users. */
@Service
public class UserRegistrationService {

  private final UserAccountRepository users;
  private final PasswordHashingGateway passwordHashing;

  /**
   * Creates the registration service.
   *
   * @param users account persistence port
   * @param passwordHashing password hashing port
   */
  public UserRegistrationService(
      UserAccountRepository users, PasswordHashingGateway passwordHashing) {
    this.users = users;
    this.passwordHashing = passwordHashing;
  }

  /**
   * Registers a new enabled organization user.
   *
   * @param command validated registration input
   * @return registered user view
   * @throws ConflictException when username or email is already registered
   */
  @Transactional
  public RegisteredUserView register(RegisterUserCommand command) {
    String username = command.username().trim();
    String normalizedEmail = command.email().trim().toLowerCase(Locale.ROOT);
    if (users.existsByUsername(username)) {
      throw new ConflictException("Username is already registered.");
    }
    if (users.existsByNormalizedEmail(normalizedEmail)) {
      throw new ConflictException("Email is already registered.");
    }
    Long id = SnowflakeIdGenerator.systemDefault().nextId();
    UserAccount saved =
        users.save(
            UserAccount.register(
                id, username, command.email(), passwordHashing.hash(command.password())));
    return new RegisteredUserView(saved.id(), saved.username(), saved.email());
  }
}
