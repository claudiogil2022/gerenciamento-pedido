package com.almcom.gerenciamentopedido.api;

import com.almcom.gerenciamentopedido.api.dto.CreateOrderRequest;
import com.almcom.gerenciamentopedido.api.dto.OrderResponse;
import com.almcom.gerenciamentopedido.application.service.OrderService;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    public ResponseEntity<OrderResponse> create(@Valid @RequestBody CreateOrderRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(orderService.createOrder(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(orderService.getById(id));
    }

    @GetMapping("/external/{externalOrderId}")
    public ResponseEntity<OrderResponse> findByExternalOrderId(@PathVariable String externalOrderId) {
        return ResponseEntity.ok(orderService.getByExternalOrderId(externalOrderId));
    }

    @GetMapping
    public ResponseEntity<Page<OrderResponse>> list(@ParameterObject @PageableDefault(size = 50) Pageable pageable) {
        return ResponseEntity.ok(orderService.list(pageable));
    }
}

