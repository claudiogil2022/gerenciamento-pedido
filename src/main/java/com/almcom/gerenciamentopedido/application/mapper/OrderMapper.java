package com.almcom.gerenciamentopedido.application.mapper;

import com.almcom.gerenciamentopedido.api.dto.CreateOrderItemRequest;
import com.almcom.gerenciamentopedido.api.dto.CreateOrderRequest;
import com.almcom.gerenciamentopedido.api.dto.OrderItemResponse;
import com.almcom.gerenciamentopedido.api.dto.OrderResponse;
import com.almcom.gerenciamentopedido.domain.OrderItem;
import com.almcom.gerenciamentopedido.domain.OrderStatus;
import com.almcom.gerenciamentopedido.infrastructure.persistence.entity.OrderEntity;
import com.almcom.gerenciamentopedido.infrastructure.persistence.entity.OrderItemEntity;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Component
public class OrderMapper {

    public OrderEntity toEntity(CreateOrderRequest request, BigDecimal totalAmount) {
        OrderEntity orderEntity = new OrderEntity();
        orderEntity.setExternalOrderId(request.externalOrderId());
        orderEntity.setStatus(OrderStatus.CALCULATED);
        orderEntity.setCreatedAt(Instant.now());
        orderEntity.setTotalAmount(totalAmount);

        request.items().forEach(item -> orderEntity.addItem(toItemEntity(item)));
        return orderEntity;
    }

    public List<OrderItem> toDomainItems(CreateOrderRequest request) {
        return request.items().stream()
                .map(item -> new OrderItem(item.sku(), item.unitPrice(), item.quantity()))
                .toList();
    }

    public OrderResponse toResponse(OrderEntity entity) {
        List<OrderItemResponse> items = entity.getItems().stream()
                .map(item -> new OrderItemResponse(item.getSku(), item.getUnitPrice(), item.getQuantity(), item.getSubtotal()))
                .toList();

        return new OrderResponse(
                entity.getId(),
                entity.getExternalOrderId(),
                entity.getStatus(),
                entity.getTotalAmount(),
                entity.getCreatedAt(),
                items
        );
    }

    private OrderItemEntity toItemEntity(CreateOrderItemRequest item) {
        OrderItemEntity entity = new OrderItemEntity();
        entity.setSku(item.sku());
        entity.setUnitPrice(item.unitPrice());
        entity.setQuantity(item.quantity());
        entity.setSubtotal(item.unitPrice().multiply(BigDecimal.valueOf(item.quantity())));
        return entity;
    }
}

