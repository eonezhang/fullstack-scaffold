package cn.tripcrm.authserver.ui.assembler;

import org.springframework.stereotype.Component;

import cn.tripcrm.authserver.application.dto.RegisterUserCommand;
import cn.tripcrm.authserver.ui.model.RegisterUserRequest;

/** Converts registration HTTP payloads to application inputs. */
@Component
public class UserRegistrationAssembler {

  /**
   * Converts a request to a registration command.
   *
   * @param request validated HTTP request
   * @return application command
   */
  public RegisterUserCommand toCommand(RegisterUserRequest request) {
    return new RegisterUserCommand(request.username(), request.email(), request.password());
  }
}
