package com.almcom.gerenciamentopedido.application.service;

import com.almcom.gerenciamentopedido.api.dto.CreateOrderRequest;
import com.almcom.gerenciamentopedido.api.dto.OrderResponse;
import com.almcom.gerenciamentopedido.application.exception.DuplicateOrderException;
import com.almcom.gerenciamentopedido.application.exception.OrderNotFoundException;
import com.almcom.gerenciamentopedido.application.mapper.OrderMapper;
import com.almcom.gerenciamentopedido.application.port.OrderRepositoryPort;
import com.almcom.gerenciamentopedido.domain.OrderTotalCalculator;
import com.almcom.gerenciamentopedido.infrastructure.persistence.entity.OrderEntity;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class OrderServiceImpl implements OrderService {

    private final OrderRepositoryPort orderRepository;
    private final OrderTotalCalculator totalCalculator;
    private final OrderMapper orderMapper;

    public OrderServiceImpl(OrderRepositoryPort orderRepository,
                            OrderTotalCalculator totalCalculator,
                            OrderMapper orderMapper) {
        this.orderRepository = orderRepository;
        this.totalCalculator = totalCalculator;
        this.orderMapper = orderMapper;
    }

    @Override
    @Transactional
    public OrderResponse createOrder(CreateOrderRequest request) {
        if (orderRepository.existsByExternalOrderId(request.externalOrderId())) {
            throw new DuplicateOrderException("Pedido com externalOrderId '%s' ja existe"
                    .formatted(request.externalOrderId()));
        }

        BigDecimal totalAmount = totalCalculator.calculate(orderMapper.toDomainItems(request));
        OrderEntity entity = orderMapper.toEntity(request, totalAmount);

        try {
            return orderMapper.toResponse(orderRepository.save(entity));
        } catch (DataIntegrityViolationException e) {
            // Defesa para concorrencia: evita duplicidade que passou na verificacao previa.
            throw new DuplicateOrderException("Pedido com externalOrderId '%s' ja existe"
                    .formatted(request.externalOrderId()));
        }
    }

    @Override
    @Transactional(readOnly = true)
    public OrderResponse getById(Long id) {
        return orderRepository.findById(id)
                .map(orderMapper::toResponse)
                .orElseThrow(() -> new OrderNotFoundException("Pedido '%s' nao encontrado".formatted(id)));
    }

    @Override
    @Transactional(readOnly = true)
    public OrderResponse getByExternalOrderId(String externalOrderId) {
        return orderRepository.findByExternalOrderId(externalOrderId)
                .map(orderMapper::toResponse)
                .orElseThrow(() -> new OrderNotFoundException("Pedido '%s' nao encontrado".formatted(externalOrderId)));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<OrderResponse> list(Pageable pageable) {
        return orderRepository.findAll(pageable).map(orderMapper::toResponse);
    }
}

