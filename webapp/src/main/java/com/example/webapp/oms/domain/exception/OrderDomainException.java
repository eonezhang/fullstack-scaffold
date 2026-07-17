package com.example.webapp.oms.domain.exception;

import cn.tripcrm.common.exception.BadRequestException;

public class OrderDomainException extends BadRequestException {
  private static final long serialVersionUID = 1L;

  /**
   * Creates an order domain exception.
   *
   * @param message exception message
   */
  public OrderDomainException(String message) {
    super(message);
  }
}
