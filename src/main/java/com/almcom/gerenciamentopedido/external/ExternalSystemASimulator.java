package com.almcom.gerenciamentopedido.external;

import com.almcom.gerenciamentopedido.api.dto.CreateOrderItemRequest;
import com.almcom.gerenciamentopedido.api.dto.CreateOrderRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
@ConditionalOnProperty(name = "external.system-a.enabled", havingValue = "true")
public class ExternalSystemASimulator {

    private static final Logger log = LoggerFactory.getLogger(ExternalSystemASimulator.class);
    private final RestTemplate restTemplate;
    private final String orderServiceUrl;

    public ExternalSystemASimulator(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
        this.orderServiceUrl = "http://localhost:8080/api/orders";
    }

    @Scheduled(fixedDelay = 5000, initialDelay = 2000)
    public void sendOrdersToOrderService() {
        try {
            CreateOrderRequest order = generateRandomOrder();
            log.info("Sistema A: Enviando pedido {} para o serviço de pedidos", order.externalOrderId());

            restTemplate.postForObject(orderServiceUrl, order, Object.class);
            log.info("Sistema A: Pedido {} recebido e processado com sucesso", order.externalOrderId());
        } catch (Exception e) {
            log.warn("Sistema A: Erro ao enviar pedido: {}", e.getMessage());
        }
    }

    private CreateOrderRequest generateRandomOrder() {
        String externalOrderId = "SIST-A-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        List<CreateOrderItemRequest> items = List.of(
                new CreateOrderItemRequest(
                        "SKU-" + (int)(Math.random() * 100),
                        new BigDecimal(Math.random() * 100).setScale(2, java.math.RoundingMode.HALF_UP),
                        (int)(Math.random() * 10) + 1
                ),
                new CreateOrderItemRequest(
                        "SKU-" + (int)(Math.random() * 100),
                        new BigDecimal(Math.random() * 50).setScale(2, java.math.RoundingMode.HALF_UP),
                        (int)(Math.random() * 5) + 1
                )
        );

        return new CreateOrderRequest(externalOrderId, items);
    }
}

