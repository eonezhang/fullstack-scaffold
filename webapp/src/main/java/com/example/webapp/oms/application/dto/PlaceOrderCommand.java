package com.example.webapp.oms.application.dto;

import java.util.List;
import java.util.Objects;

public record PlaceOrderCommand(Long customerId, String currency, List<OrderItemCommand> items) {
  public PlaceOrderCommand {
    items = List.copyOf(Objects.requireNonNull(items, "items"));
  }

  @Override
  public List<OrderItemCommand> items() {
    return List.copyOf(items);
  }
}
