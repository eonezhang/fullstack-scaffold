package com.example.webapp.oms.ui.assembler;

import org.springframework.stereotype.Component;

import com.example.webapp.oms.application.dto.OrderView;
import com.example.webapp.oms.application.dto.PaymentCommand;
import com.example.webapp.oms.application.dto.PlaceOrderCommand;
import com.example.webapp.oms.ui.model.OrderResponse;
import com.example.webapp.oms.ui.model.PaymentRequest;
import com.example.webapp.oms.ui.model.PlaceOrderRequest;

@Component
public class OrderApiAssembler {
  private final OrderApiMapper mapper;

  /**
   * Creates an API assembler.
   *
   * @param mapper MapStruct mapper used by this assembler
   */
  public OrderApiAssembler(OrderApiMapper mapper) {
    this.mapper = mapper;
  }

  /**
   * Converts a place-order request into an application command.
   *
   * @param request place-order request
   * @return place-order command
   */
  public PlaceOrderCommand toCommand(PlaceOrderRequest request) {
    return mapper.toCommand(request);
  }

  /**
   * Converts a payment request into an application command.
   *
   * @param request payment request
   * @return payment command
   */
  public PaymentCommand toCommand(PaymentRequest request) {
    return mapper.toCommand(request);
  }

  /**
   * Converts an order view into an API response.
   *
   * @param order order view
   * @return order response
   */
  public OrderResponse toResponse(OrderView order) {
    return mapper.toResponse(order);
  }
}
