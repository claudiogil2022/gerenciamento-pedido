package com.almcom.gerenciamentopedido.infrastructure.persistence;

import com.almcom.gerenciamentopedido.application.port.OrderRepositoryPort;
import com.almcom.gerenciamentopedido.infrastructure.persistence.entity.OrderEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class OrderRepositoryAdapter implements OrderRepositoryPort {

    private final OrderJpaRepository orderJpaRepository;

    public OrderRepositoryAdapter(OrderJpaRepository orderJpaRepository) {
        this.orderJpaRepository = orderJpaRepository;
    }

    @Override
    public OrderEntity save(OrderEntity order) {
        return orderJpaRepository.save(order);
    }

    @Override
    public Optional<OrderEntity> findById(Long id) {
        return orderJpaRepository.findById(id);
    }

    @Override
    public Optional<OrderEntity> findByExternalOrderId(String externalOrderId) {
        return orderJpaRepository.findByExternalOrderId(externalOrderId);
    }

    @Override
    public boolean existsByExternalOrderId(String externalOrderId) {
        return orderJpaRepository.existsByExternalOrderId(externalOrderId);
    }

    @Override
    public Page<OrderEntity> findAll(Pageable pageable) {
        return orderJpaRepository.findAll(pageable);
    }
}

