package com.example.webapp.oms.application.assembler;

import org.mapstruct.Mapper;

import com.example.webapp.oms.application.dto.OrderItemCommand;
import com.example.webapp.oms.application.dto.OrderItemView;
import com.example.webapp.oms.application.dto.OrderView;
import com.example.webapp.oms.application.dto.PaymentView;
import com.example.webapp.oms.domain.model.Order;
import com.example.webapp.oms.domain.model.OrderItem;
import com.example.webapp.oms.domain.model.Payment;

@Mapper(componentModel = "spring")
public interface OrderApplicationMapper {
  /**
   * Converts an item command into a domain order item.
   *
   * @param id generated item identifier
   * @param command item command
   * @return domain order item
   */
  default OrderItem toOrderItem(Long id, OrderItemCommand command) {
    return OrderItem.create(
        id, command.sku(), command.itemName(), command.quantity(), command.unitPrice());
  }

  /**
   * Converts a domain order into an application view.
   *
   * @param order domain order
   * @return order view
   */
  OrderView toOrderView(Order order);

  /**
   * Converts a domain order item into an application view.
   *
   * @param item domain order item
   * @return item view
   */
  OrderItemView toOrderItemView(OrderItem item);

  /**
   * Converts a domain payment into an application view.
   *
   * @param payment domain payment
   * @return payment view
   */
  PaymentView toPaymentView(Payment payment);
}
