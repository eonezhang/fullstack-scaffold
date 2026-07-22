package cn.tripcrm.cmsserver.organization.domain.exception;

import cn.tripcrm.common.exception.ConflictException;

/** Raised when an organization or invitation transition is not currently valid. */
public class OrganizationStateException extends ConflictException {

  private static final long serialVersionUID = 1L;

  /**
   * Creates a state conflict.
   *
   * @param message user-facing conflict detail
   */
  public OrganizationStateException(String message) {
    super(message);
  }
}
