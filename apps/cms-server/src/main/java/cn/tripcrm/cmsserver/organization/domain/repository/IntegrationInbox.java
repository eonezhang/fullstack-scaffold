package cn.tripcrm.cmsserver.organization.domain.repository;

import cn.tripcrm.common.integration.IntegrationEnvelope;

/** Idempotency ledger for consumed membership results. */
public interface IntegrationInbox {

  /**
   * Records a consumed message if it has not been processed.
   *
   * @param envelope consumed result envelope
   * @return true when processing should continue
   */
  boolean begin(IntegrationEnvelope envelope);
}
