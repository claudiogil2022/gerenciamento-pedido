package com.almcom.gerenciamentopedido.domain;

import java.math.BigDecimal;
import java.util.List;

public interface OrderTotalCalculator {
    BigDecimal calculate(List<OrderItem> items);
}

