package com.almcom.gerenciamentopedido.api.dto;

import java.math.BigDecimal;

public record OrderItemResponse(
        String sku,
        BigDecimal unitPrice,
        Integer quantity,
        BigDecimal subtotal
) {
}

