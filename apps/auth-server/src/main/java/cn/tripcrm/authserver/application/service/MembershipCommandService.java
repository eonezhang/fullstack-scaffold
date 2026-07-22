package cn.tripcrm.authserver.application.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cn.tripcrm.authserver.domain.model.MembershipRequest;
import cn.tripcrm.authserver.domain.model.MembershipResult;
import cn.tripcrm.authserver.domain.repository.MembershipSagaRepository;

/** Handles idempotent cross-service membership commands. */
@Service
public class MembershipCommandService {

  private static final Logger LOGGER = LoggerFactory.getLogger(MembershipCommandService.class);

  private final MembershipSagaRepository repository;

  /**
   * Creates the command service.
   *
   * @param repository atomic saga persistence port
   */
  public MembershipCommandService(MembershipSagaRepository repository) {
    this.repository = repository;
  }

  /**
   * Processes one membership command transactionally.
   *
   * @param request parsed command
   * @return command result
   */
  @Transactional
  public MembershipResult ensureMembership(MembershipRequest request) {
    if (LOGGER.isTraceEnabled()) {
      LOGGER.trace(
          "Auth membership command processing messageId={} correlationId={} organizationId={} "
              + "userId={} role={}",
          request.messageId(),
          request.correlationId(),
          request.organizationId(),
          request.userId(),
          request.role());
    }
    MembershipResult result = repository.process(request);
    if (LOGGER.isTraceEnabled()) {
      LOGGER.trace(
          "Auth membership command processed messageId={} correlationId={} organizationId={} "
              + "userId={} role={} success={} duplicate={} errorCode={}",
          request.messageId(),
          result.correlationId(),
          result.organizationId(),
          result.userId(),
          result.role(),
          result.success(),
          result.duplicate(),
          result.errorCode());
    }
    return result;
  }
}
