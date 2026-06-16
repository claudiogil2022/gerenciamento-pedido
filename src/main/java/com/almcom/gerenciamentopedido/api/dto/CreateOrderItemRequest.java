package com.almcom.gerenciamentopedido.api.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record CreateOrderItemRequest(
        @NotBlank(message = "sku e obrigatorio")
        String sku,
        @NotNull(message = "unitPrice e obrigatorio")
        @DecimalMin(value = "0.01", message = "unitPrice deve ser maior que zero")
        BigDecimal unitPrice,
        @NotNull(message = "quantity e obrigatorio")
        @Min(value = 1, message = "quantity deve ser no minimo 1")
        Integer quantity
) {
}

