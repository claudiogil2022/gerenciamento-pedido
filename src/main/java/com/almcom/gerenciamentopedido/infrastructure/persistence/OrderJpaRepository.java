package com.almcom.gerenciamentopedido.infrastructure.persistence;

import com.almcom.gerenciamentopedido.infrastructure.persistence.entity.OrderEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface OrderJpaRepository extends JpaRepository<OrderEntity, Long> {
    Optional<OrderEntity> findByExternalOrderId(String externalOrderId);

    boolean existsByExternalOrderId(String externalOrderId);
}

