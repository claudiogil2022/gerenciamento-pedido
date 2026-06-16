# Integração - Sistema A e Sistema B

## Fluxo

Sistema A (produtor) envia pedidos via `POST /api/orders` → serviço calcula e persiste → Sistema B (consumidor) consulta via `GET /api/orders?page=0&size=10`

## Sistema A - Produtor de Pedidos

A classe `ExternalSystemASimulator` envia pedidos a cada 5 segundos.

**O que faz:**
- Gera `externalOrderId` único
- Cria 2 itens com SKU, unitPrice e quantity aleatórios
- Faz POST para `/api/orders`
- Se sucesso (201), loga confirmação

**Como rodar:**
```bash
$env:SPRING_PROFILES_ACTIVE="demo"
mvn spring-boot:run
```

Veja os logs: "Sistema A: Pedido ... processado com sucesso"

## Sistema B - Consumidor de Pedidos

A classe `ExternalSystemBSimulator` consulta pedidos a cada 8 segundos.

**O que faz:**
- Faz GET em `/api/orders?page=0&size=10`
- Lê total de pedidos
- Exibe cada pedido (externalOrderId, status, total, itens)

**Logs esperados:**
```
Sistema B: Recebido 10 pedido(s) do serviço (Total: 25)
  - Pedido: SIST-A-XXXX | Status: CALCULATED | Total: 413.03 | Itens: 2
  - Pedido: SIST-A-YYYY | Status: CALCULATED | Total: 245.60 | Itens: 2
```

## Endpoints para testar

```bash
# Criar pedido (simula Sistema A)
POST /api/orders
Body: {
  "externalOrderId": "TEST-001",
  "items": [
    { "sku": "SKU-A", "unitPrice": 10.0, "quantity": 2 },
    { "sku": "SKU-B", "unitPrice": 5.0, "quantity": 1 }
  ]
}

# Listar pedidos (simula Sistema B)
GET /api/orders?page=0&size=10

# Buscar pedido específico
GET /api/orders/external/TEST-001
```

## Proteção contra duplicidade

Se tentar enviar o mesmo `externalOrderId` duas vezes, retorna `409 Conflict`.

Proteção em dois níveis:
1. Check na aplicação (`existsByExternalOrderId`)
2. Constraint UNIQUE no banco

