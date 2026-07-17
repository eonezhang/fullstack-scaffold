package com.example.webapp.oms.application.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

import com.example.webapp.oms.domain.model.OrderStatus;

public record OrderView(
    Long id,
    Long customerId,
    OrderStatus status,
    BigDecimal totalAmount,
    String currency,
    List<OrderItemView> items,
    List<PaymentView> payments) {
  public OrderView {
    items = List.copyOf(Objects.requireNonNull(items, "items"));
    payments = List.copyOf(Objects.requireNonNull(payments, "payments"));
  }

  @Override
  public List<OrderItemView> items() {
    return List.copyOf(items);
  }

  @Override
  public List<PaymentView> payments() {
    return List.copyOf(payments);
  }
}
