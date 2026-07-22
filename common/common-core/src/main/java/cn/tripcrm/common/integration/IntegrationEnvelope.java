package cn.tripcrm.common.integration;

import java.time.Instant;
import java.util.Map;

/** Versioned transport-neutral integration message. */
public record IntegrationEnvelope(
    String messageId,
    String messageType,
    int schemaVersion,
    String correlationId,
    Instant occurredAt,
    Map<String, Object> payload) {

  /** Defensively copies the payload. */
  public IntegrationEnvelope {
    payload = Map.copyOf(payload);
  }

  /**
   * Returns an immutable payload.
   *
   * @return immutable message payload
   */
  @Override
  public Map<String, Object> payload() {
    return Map.copyOf(payload);
  }
}
