package cn.tripcrm.authserver.domain.repository;

import cn.tripcrm.authserver.domain.model.MembershipRequest;
import cn.tripcrm.authserver.domain.model.MembershipResult;

/** Atomic inbox, membership, and result-outbox persistence port. */
public interface MembershipSagaRepository {

  /**
   * Ensures a role and records exactly one result for an integration message.
   *
   * @param request membership request
   * @return processing result, marked duplicate when previously consumed
   */
  MembershipResult process(MembershipRequest request);
}
