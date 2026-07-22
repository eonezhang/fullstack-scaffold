package cn.tripcrm.cmsserver.organization.domain.repository;

import cn.tripcrm.common.integration.IntegrationEnvelope;

/** Transactional outbound integration-message port. */
public interface IntegrationOutbox {

  /**
   * Enqueues a versioned membership command.
   *
   * @param envelope integration envelope
   * @param aggregateType saga aggregate type
   * @param aggregateId saga aggregate identifier
   * @param actorId authenticated actor identifier
   */
  void enqueue(IntegrationEnvelope envelope, String aggregateType, Long aggregateId, Long actorId);
}
