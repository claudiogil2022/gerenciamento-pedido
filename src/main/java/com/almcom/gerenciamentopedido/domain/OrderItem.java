package com.almcom.gerenciamentopedido.domain;

import java.math.BigDecimal;

public record OrderItem(String sku, BigDecimal unitPrice, int quantity) {

    public BigDecimal subtotal() {
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }
}

