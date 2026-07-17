package com.example.webapp.oms.ui.model;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record OrderItemRequest(
    @NotBlank @Size(max = 100) String sku,
    @NotBlank @Size(max = 255) String itemName,
    @NotNull @Positive Integer quantity,
    @NotNull @DecimalMin("0.01") BigDecimal unitPrice) {}
