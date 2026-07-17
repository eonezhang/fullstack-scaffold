package com.example.webapp.oms.ui.model;

import java.math.BigDecimal;
import java.time.Instant;

import com.example.webapp.oms.domain.model.PaymentMethod;
import com.example.webapp.oms.domain.model.PaymentStatus;

public record PaymentResponse(
    Long id,
    BigDecimal amount,
    String currency,
    PaymentMethod method,
    PaymentStatus status,
    String transactionId,
    Instant processedAt) {}
