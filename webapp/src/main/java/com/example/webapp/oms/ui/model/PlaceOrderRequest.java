package com.example.webapp.oms.ui.model;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

public record PlaceOrderRequest(
    @NotNull @Positive Long customerId,
    @NotNull @Pattern(regexp = "[A-Z]{3}") String currency,
    @NotEmpty List<@Valid OrderItemRequest> items) {
  public PlaceOrderRequest {
    items = items == null ? List.of() : List.copyOf(items);
  }

  @Override
  public List<OrderItemRequest> items() {
    return List.copyOf(items);
  }
}
