package com.example.webapp.oms.application.assembler;

import org.springframework.stereotype.Component;

import com.example.webapp.oms.application.dto.OrderItemCommand;
import com.example.webapp.oms.application.dto.OrderView;
import com.example.webapp.oms.domain.model.Order;
import com.example.webapp.oms.domain.model.OrderItem;

@Component
public class OrderApplicationAssembler {
  private final OrderApplicationMapper mapper;

  /**
   * Creates an application assembler.
   *
   * @param mapper MapStruct mapper used by this assembler
   */
  public OrderApplicationAssembler(OrderApplicationMapper mapper) {
    this.mapper = mapper;
  }

  /**
   * Converts an item command into a domain order item.
   *
   * @param id generated item identifier
   * @param command item command
   * @return domain order item
   */
  public OrderItem toOrderItem(Long id, OrderItemCommand command) {
    return mapper.toOrderItem(id, command);
  }

  /**
   * Converts a domain order into an application view.
   *
   * @param order domain order
   * @return order view
   */
  public OrderView toView(Order order) {
    return mapper.toOrderView(order);
  }
}
