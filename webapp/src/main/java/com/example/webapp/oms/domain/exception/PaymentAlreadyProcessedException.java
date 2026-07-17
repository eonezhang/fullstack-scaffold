package com.example.webapp.oms.domain.exception;

import cn.tripcrm.common.exception.ConflictException;

public class PaymentAlreadyProcessedException extends ConflictException {
  private static final long serialVersionUID = 1L;

  /**
   * Creates a duplicate-payment exception.
   *
   * @param transactionId duplicated payment transaction identifier
   */
  public PaymentAlreadyProcessedException(String transactionId) {
    super("Payment transaction '" + transactionId + "' has already been processed.");
  }
}
