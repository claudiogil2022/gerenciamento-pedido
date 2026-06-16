package com.almcom.gerenciamentopedido.external;

import com.fasterxml.jackson.databind.JsonNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
@ConditionalOnProperty(name = "external.system-b.enabled", havingValue = "true")
public class ExternalSystemBSimulator {

    private static final Logger log = LoggerFactory.getLogger(ExternalSystemBSimulator.class);
    private final RestTemplate restTemplate;
    private final String orderServiceUrl;

    public ExternalSystemBSimulator(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
        this.orderServiceUrl = "http://localhost:8080/api/orders";
    }

    @Scheduled(fixedDelay = 8000, initialDelay = 3000)
    public void syncOrdersFromOrderService() {
        try {
            log.info("Sistema B: Iniciando sincronização de pedidos do serviço de pedidos");

            JsonNode response = restTemplate.getForObject(
                    orderServiceUrl + "?page=0&size=10",
                    JsonNode.class
            );

            if (response != null && response.has("content")) {
                int totalElements = response.get("totalElements").asInt();
                int contentSize = response.get("content").size();

                if (contentSize > 0) {
                    log.info("Sistema B: Recebido {} pedido(s) do serviço (Total: {})", contentSize, totalElements);
                    response.get("content").forEach(order ->
                        log.info("  - Pedido: {} | Status: {} | Total: {} | Itens: {}",
                                order.get("externalOrderId").asText(),
                                order.get("status").asText(),
                                order.get("totalAmount").asDouble(),
                                order.get("items").size())
                    );
                } else {
                    log.info("Sistema B: Nenhum pedido disponível no momento");
                }
            }
        } catch (Exception e) {
            log.warn("Sistema B: Erro ao sincronizar pedidos: {}", e.getMessage());
        }
    }
}

