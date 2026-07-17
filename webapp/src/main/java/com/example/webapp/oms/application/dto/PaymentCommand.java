package com.example.webapp.oms.application.dto;

import java.math.BigDecimal;

import com.example.webapp.oms.domain.model.PaymentMethod;

public record PaymentCommand(
    BigDecimal amount, String currency, PaymentMethod method, String transactionId) {}
