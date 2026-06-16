package com.almcom.gerenciamentopedido.domain;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
public class DefaultOrderTotalCalculator implements OrderTotalCalculator {

    @Override
    public BigDecimal calculate(List<OrderItem> items) {
        return items.stream()
                .map(OrderItem::subtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}

