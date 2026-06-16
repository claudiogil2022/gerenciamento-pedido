package com.almcom.gerenciamentopedido.api.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record CreateOrderRequest(
        @NotBlank(message = "externalOrderId e obrigatorio")
        String externalOrderId,
        @NotEmpty(message = "items deve conter ao menos um item")
        List<@Valid CreateOrderItemRequest> items
) {
}

