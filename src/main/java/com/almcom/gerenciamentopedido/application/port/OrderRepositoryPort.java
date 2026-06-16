package com.almcom.gerenciamentopedido.application.port;

import com.almcom.gerenciamentopedido.infrastructure.persistence.entity.OrderEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface OrderRepositoryPort {
    OrderEntity save(OrderEntity order);

    Optional<OrderEntity> findById(Long id);

    Optional<OrderEntity> findByExternalOrderId(String externalOrderId);

    boolean existsByExternalOrderId(String externalOrderId);

    Page<OrderEntity> findAll(Pageable pageable);
}

