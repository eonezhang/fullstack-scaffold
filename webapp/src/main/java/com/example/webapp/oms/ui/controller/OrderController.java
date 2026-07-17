package com.example.webapp.oms.ui.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.webapp.oms.application.dto.OrderView;
import com.example.webapp.oms.application.service.OrderService;
import com.example.webapp.oms.ui.assembler.OrderApiAssembler;
import com.example.webapp.oms.ui.model.OrderResponse;
import com.example.webapp.oms.ui.model.PaymentRequest;
import com.example.webapp.oms.ui.model.PlaceOrderRequest;

@RestController
@RequestMapping("/api/oms/orders")
@Tag(name = "Orders", description = "Order management APIs")
public class OrderController {
  private final OrderService orderService;
  private final OrderApiAssembler assembler;

  /**
   * Creates an order controller.
   *
   * @param orderService order use-case service
   * @param assembler assembler for API and application DTOs
   */
  public OrderController(OrderService orderService, OrderApiAssembler assembler) {
    this.orderService = orderService;
    this.assembler = assembler;
  }

  /**
   * Places a new order.
   *
   * @param request place-order request
   * @return created order response
   */
  @PostMapping
  @Operation(
      summary = "Place an order",
      responses = {
        @ApiResponse(
            responseCode = "201",
            description = "Order placed",
            content = @Content(schema = @Schema(implementation = OrderResponse.class))),
        @ApiResponse(responseCode = "400", description = "Invalid order request")
      })
  public ResponseEntity<OrderResponse> placeOrder(@Valid @RequestBody PlaceOrderRequest request) {
    OrderView order = orderService.placeOrder(assembler.toCommand(request));
    return ResponseEntity.status(HttpStatus.CREATED).body(assembler.toResponse(order));
  }

  /**
   * Processes payment for an order.
   *
   * @param orderId order identifier
   * @param request payment request
   * @return paid order response
   */
  @PostMapping("/{orderId}/payments")
  @Operation(
      summary = "Process order payment",
      responses = {
        @ApiResponse(
            responseCode = "200",
            description = "Payment processed",
            content = @Content(schema = @Schema(implementation = OrderResponse.class))),
        @ApiResponse(responseCode = "400", description = "Invalid payment request"),
        @ApiResponse(responseCode = "404", description = "Order not found"),
        @ApiResponse(responseCode = "409", description = "Payment transaction already processed")
      })
  public OrderResponse processPayment(
      @Parameter(description = "Order identifier", required = true) @PathVariable Long orderId,
      @Valid @RequestBody PaymentRequest request) {
    return assembler.toResponse(orderService.processPayment(orderId, assembler.toCommand(request)));
  }

  /**
   * Finds an order by identifier.
   *
   * @param orderId order identifier
   * @return order response
   */
  @GetMapping("/{orderId}")
  @Operation(
      summary = "Find order",
      responses = {
        @ApiResponse(
            responseCode = "200",
            description = "Order found",
            content = @Content(schema = @Schema(implementation = OrderResponse.class))),
        @ApiResponse(responseCode = "404", description = "Order not found")
      })
  public OrderResponse findById(
      @Parameter(description = "Order identifier", required = true) @PathVariable Long orderId) {
    return assembler.toResponse(orderService.findById(orderId));
  }
}
