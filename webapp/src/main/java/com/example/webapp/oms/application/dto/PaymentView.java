package com.example.webapp.oms.application.dto;

import java.math.BigDecimal;
import java.time.Instant;

import com.example.webapp.oms.domain.model.PaymentMethod;
import com.example.webapp.oms.domain.model.PaymentStatus;

public record PaymentView(
    Long id,
    BigDecimal amount,
    String currency,
    PaymentMethod method,
    PaymentStatus status,
    String transactionId,
    Instant processedAt) {}
