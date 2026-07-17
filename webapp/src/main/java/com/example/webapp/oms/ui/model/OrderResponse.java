package com.example.webapp.oms.ui.model;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

import com.example.webapp.oms.domain.model.OrderStatus;

public record OrderResponse(
    Long id,
    Long customerId,
    OrderStatus status,
    BigDecimal totalAmount,
    String currency,
    List<OrderItemResponse> items,
    List<PaymentResponse> payments) {
  public OrderResponse {
    items = List.copyOf(Objects.requireNonNull(items, "items"));
    payments = List.copyOf(Objects.requireNonNull(payments, "payments"));
  }

  @Override
  public List<OrderItemResponse> items() {
    return List.copyOf(items);
  }

  @Override
  public List<PaymentResponse> payments() {
    return List.copyOf(payments);
  }
}
