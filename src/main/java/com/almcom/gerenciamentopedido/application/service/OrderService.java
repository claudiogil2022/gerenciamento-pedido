package com.almcom.gerenciamentopedido.application.service;

import com.almcom.gerenciamentopedido.api.dto.CreateOrderRequest;
import com.almcom.gerenciamentopedido.api.dto.OrderResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface OrderService {
    OrderResponse createOrder(CreateOrderRequest request);

    OrderResponse getById(Long id);

    OrderResponse getByExternalOrderId(String externalOrderId);

    Page<OrderResponse> list(Pageable pageable);
}

