package com.example.webapp.oms.ui.assembler;

import org.mapstruct.Mapper;

import com.example.webapp.oms.application.dto.OrderItemCommand;
import com.example.webapp.oms.application.dto.OrderItemView;
import com.example.webapp.oms.application.dto.OrderView;
import com.example.webapp.oms.application.dto.PaymentCommand;
import com.example.webapp.oms.application.dto.PaymentView;
import com.example.webapp.oms.application.dto.PlaceOrderCommand;
import com.example.webapp.oms.ui.model.OrderItemRequest;
import com.example.webapp.oms.ui.model.OrderItemResponse;
import com.example.webapp.oms.ui.model.OrderResponse;
import com.example.webapp.oms.ui.model.PaymentRequest;
import com.example.webapp.oms.ui.model.PaymentResponse;
import com.example.webapp.oms.ui.model.PlaceOrderRequest;

@Mapper(componentModel = "spring")
public interface OrderApiMapper {
  /**
   * Converts a place-order request into an application command.
   *
   * @param request place-order request
   * @return place-order command
   */
  PlaceOrderCommand toCommand(PlaceOrderRequest request);

  /**
   * Converts an order-item request into an application command.
   *
   * @param request order-item request
   * @return order-item command
   */
  OrderItemCommand toCommand(OrderItemRequest request);

  /**
   * Converts a payment request into an application command.
   *
   * @param request payment request
   * @return payment command
   */
  PaymentCommand toCommand(PaymentRequest request);

  /**
   * Converts an order view into an API response.
   *
   * @param order order view
   * @return order response
   */
  OrderResponse toResponse(OrderView order);

  /**
   * Converts an item view into an API response.
   *
   * @param item item view
   * @return item response
   */
  OrderItemResponse toResponse(OrderItemView item);

  /**
   * Converts a payment view into an API response.
   *
   * @param payment payment view
   * @return payment response
   */
  PaymentResponse toResponse(PaymentView payment);
}
