package com.example.webapp.oms.domain.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;

import com.example.webapp.oms.domain.exception.OrderDomainException;

public class Payment {
  private Long id;
  private BigDecimal amount;
  private String currency;
  private PaymentMethod method;
  private PaymentStatus status;
  private String transactionId;
  private Instant processedAt;

  public Payment() {}

  public Payment(
      Long id,
      BigDecimal amount,
      String currency,
      PaymentMethod method,
      PaymentStatus status,
      String transactionId,
      Instant processedAt) {
    this.id = id;
    this.amount = amount;
    this.currency = currency;
    this.method = method;
    this.status = status;
    this.transactionId = transactionId;
    this.processedAt = processedAt;
  }

  public static Payment process(
      Long id, BigDecimal amount, String currency, PaymentMethod method, String transactionId) {
    if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
      throw new OrderDomainException("Payment amount must be greater than zero.");
    }
    if (method == null) {
      throw new OrderDomainException("Payment method is required.");
    }
    if (Objects.requireNonNullElse(currency, "").isBlank()) {
      throw new OrderDomainException("Payment currency is required.");
    }
    if (Objects.requireNonNullElse(transactionId, "").isBlank()) {
      throw new OrderDomainException("Payment transaction ID is required.");
    }

    return new Payment(
        id, amount, currency, method, PaymentStatus.PROCESSED, transactionId, Instant.now());
  }

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public BigDecimal getAmount() {
    return amount;
  }

  public void setAmount(BigDecimal amount) {
    this.amount = amount;
  }

  public String getCurrency() {
    return currency;
  }

  public void setCurrency(String currency) {
    this.currency = currency;
  }

  public PaymentMethod getMethod() {
    return method;
  }

  public void setMethod(PaymentMethod method) {
    this.method = method;
  }

  public PaymentStatus getStatus() {
    return status;
  }

  public void setStatus(PaymentStatus status) {
    this.status = status;
  }

  public String getTransactionId() {
    return transactionId;
  }

  public void setTransactionId(String transactionId) {
    this.transactionId = transactionId;
  }

  public Instant getProcessedAt() {
    return processedAt;
  }

  public void setProcessedAt(Instant processedAt) {
    this.processedAt = processedAt;
  }
}
