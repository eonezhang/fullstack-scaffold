package cn.tripcrm.cmsserver.organization.infrastructure.gateway;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import cn.tripcrm.cmsserver.organization.domain.repository.EmailGateway;

/** Development email adapter that logs the frontend acceptance link. */
@Component
public class LoggingEmailGateway implements EmailGateway {

  private static final Logger LOGGER = LoggerFactory.getLogger(LoggingEmailGateway.class);

  /** {@inheritDoc} */
  @Override
  public void sendInvitation(String email, String organizationName, String acceptanceLink) {
    LOGGER.info(
        "Development invitation for {} to join {}: {}", email, organizationName, acceptanceLink);
  }
}
