package com.almcom.gerenciamentopedido.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class DefaultOrderTotalCalculatorTest {

    private final DefaultOrderTotalCalculator calculator = new DefaultOrderTotalCalculator();

    @Test
    void shouldCalculateOrderTotalUsingUnitPriceTimesQuantity() {
        List<OrderItem> items = List.of(
                new OrderItem("SKU-01", new BigDecimal("10.00"), 2),
                new OrderItem("SKU-02", new BigDecimal("5.50"), 3)
        );

        BigDecimal total = calculator.calculate(items);

        assertThat(total).isEqualByComparingTo("36.50");
    }
}

