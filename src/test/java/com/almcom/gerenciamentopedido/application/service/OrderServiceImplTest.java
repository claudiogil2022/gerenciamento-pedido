package com.almcom.gerenciamentopedido.application.service;

import com.almcom.gerenciamentopedido.api.dto.CreateOrderItemRequest;
import com.almcom.gerenciamentopedido.api.dto.CreateOrderRequest;
import com.almcom.gerenciamentopedido.application.exception.DuplicateOrderException;
import com.almcom.gerenciamentopedido.application.mapper.OrderMapper;
import com.almcom.gerenciamentopedido.application.port.OrderRepositoryPort;
import com.almcom.gerenciamentopedido.domain.DefaultOrderTotalCalculator;
import com.almcom.gerenciamentopedido.infrastructure.persistence.entity.OrderEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderServiceImplTest {

    @Mock
    private OrderRepositoryPort orderRepository;

    private final OrderMapper orderMapper = new OrderMapper();
    private final DefaultOrderTotalCalculator calculator = new DefaultOrderTotalCalculator();

    private OrderServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new OrderServiceImpl(orderRepository, calculator, orderMapper);
    }

    @Test
    void shouldRejectDuplicateOrderByExternalId() {
        CreateOrderRequest request = sampleRequest();
        when(orderRepository.existsByExternalOrderId("EXT-1")).thenReturn(true);

        assertThatThrownBy(() -> service.createOrder(request))
                .isInstanceOf(DuplicateOrderException.class)
                .hasMessageContaining("ja existe");
    }

    @Test
    void shouldCreateOrderWhenExternalIdDoesNotExist() {
        CreateOrderRequest request = sampleRequest();

        when(orderRepository.existsByExternalOrderId("EXT-1")).thenReturn(false);
        when(orderRepository.save(any(OrderEntity.class))).thenAnswer(invocation -> {
            OrderEntity entity = invocation.getArgument(0);
            entity.setId(1L);
            entity.setCreatedAt(Instant.parse("2026-06-15T10:00:00Z"));
            return entity;
        });

        var response = service.createOrder(request);

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.totalAmount()).isEqualByComparingTo("20.00");
        assertThat(response.externalOrderId()).isEqualTo("EXT-1");
    }

    private CreateOrderRequest sampleRequest() {
        return new CreateOrderRequest(
                "EXT-1",
                List.of(new CreateOrderItemRequest("SKU", new BigDecimal("10.00"), 2))
        );
    }
}



