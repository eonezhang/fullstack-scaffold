package com.example.webapp.oms.application.service;

import org.springframework.stereotype.Component;

import com.example.webapp.oms.domain.model.Order;
import com.example.webapp.oms.domain.repository.OrderRepository;

import cn.tripcrm.common.exception.ResourceNotFoundException;

@Component
public class OrderLookup {
  private final OrderRepository orderRepository;

  /**
   * Creates an order lookup helper.
   *
   * @param orderRepository repository used to load orders
   */
  public OrderLookup(OrderRepository orderRepository) {
    this.orderRepository = orderRepository;
  }

  /**
   * Loads an order or raises a not-found exception.
   *
   * @param orderId order identifier
   * @return loaded order
   */
  public Order getOrder(Long orderId) {
    return orderRepository
        .findById(orderId)
        .orElseThrow(() -> new ResourceNotFoundException("Order", orderId));
  }
}
