package com.example.webapp.oms.domain.event;

import java.math.BigDecimal;

public record PaymentProcessed(
    Long orderId, Long paymentId, BigDecimal amount, String currency, String transactionId) {}
