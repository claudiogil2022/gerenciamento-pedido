# Gerenciamento de Pedidos

Serviço de API para gerenciar pedidos entre dois sistemas externos. Recebe pedidos, valida, calcula total e disponibiliza para consulta.

## Arquitetura e SOLID

- **S**: responsabilidades separadas por camadas (`api`, `application`, `domain`, `infrastructure`).
- **O**: o calculo de total usa a interface `OrderTotalCalculator`; novas regras podem ser adicionadas sem alterar o service.
- **L**: `OrderServiceImpl` depende de contratos (`OrderRepositoryPort`, `OrderTotalCalculator`) e aceita implementacoes substitutas.
- **I**: interfaces pequenas (`OrderService`, `OrderRepositoryPort`) com metodos focados.
- **D**: alto nivel (`OrderServiceImpl`) depende de abstracoes, nao de detalhes de JPA.

## Fluxo de Integração (Sistema A → Order Service → Sistema B)

```
┌──────────────────┐          ┌────────────────────┐          ┌──────────────────┐
│ Sistema A        │          │ Order Service      │          │ Sistema B        │
│ (Produtor)       │          │ (Este Projeto)     │          │ (Consumidor)     │
└──────────────────┘          └────────────────────┘          └──────────────────┘
        │                               │                              │
        │─── POST /api/orders ───────→ │                              │
        │    (CreateOrderRequest)       │                              │
        │                               │ Calcula total               │
        │                               │ Valida duplicidade          │
        │                               │ Salva em BD                 │
        │                          ┌────────────┐                      │
        │                          │  H2 / DB   │                      │
        │                          └────────────┘                      │
        │                               │                              │
        │ ◄─── 201 (Criado) ─────────── │                              │
        │    (OrderResponse)            │                              │
        │                               │                              │
        │                               │ ← GET /api/orders ──────── │
        │                               │   (Page<OrderResponse>)     │
        │                               │                              │
```

**Inclusos:**
- `ExternalSystemASimulator`: simula Sistema A enviando pedidos periodicamente
- `ExternalSystemBSimulator`: simula Sistema B consultando pedidos periodicamente

## Requisitos cobertos

- Recebimento de pedidos via API (`POST /api/orders`).
- Calculo do total por item (`unitPrice * quantity`).
- Consulta de pedido por id e por id externo.
- Prevencao de duplicidade de pedidos por `externalOrderId` (check + constraint unica no banco).
- Pronto para alto volume com paginacao e indices.
- **Integração com Sistema A**: simulador envia pedidos
- **Integração com Sistema B**: simulador consulta pedidos

## Endpoints

- `POST /api/orders` – Receber pedido do Sistema A
- `GET /api/orders/{id}` – Consultar pedido por ID
- `GET /api/orders/external/{externalOrderId}` – Consultar pedido por ID externo
- `GET /api/orders?page=0&size=50` – Listar pedidos paginado (para Sistema B)

### Exemplo de payload

```json
{
  "externalOrderId": "A-12345",
  "items": [
    { "sku": "SKU-01", "unitPrice": 10.50, "quantity": 3 },
    { "sku": "SKU-02", "unitPrice": 7.90, "quantity": 2 }
  ]
}
```

## Swagger / OpenAPI

- Swagger UI: `http://localhost:8080/swagger-ui/index.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`

## Como executar

**Modo simples:**
```bash
mvn spring-boot:run
```

**Modo demo (com simuladores):**
```bash
$env:SPRING_PROFILES_ACTIVE="demo"
mvn spring-boot:run
```

No modo demo, o Sistema A envia pedidos a cada 5s e o Sistema B consulta a cada 8s. Você vê tudo nos logs.

## Como testar manualmente

### 1. Via Swagger UI

1. Abra `http://localhost:8080/swagger-ui/index.html`
2. Clique em "POST /api/orders"
3. Clique em "Try it out"
4. Preencha o exemplo:

```json
{
  "externalOrderId": "MANUAL-001",
  "items": [
    {
      "sku": "SKU-TESTE",
      "unitPrice": 29.99,
      "quantity": 2
    }
  ]
}
```

5. Clique em "Execute"
6. Veja o resultado com status 201 e o `totalAmount` calculado

### 2. Via cURL

```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "externalOrderId": "CURL-001",
    "items": [
      {
        "sku": "SKU-X",
        "unitPrice": 15.50,
        "quantity": 3
      }
    ]
  }'
```

### 3. Consultar pedidos

```bash
# Por ID externo
curl http://localhost:8080/api/orders/external/CURL-001

# Listar todos com paginação
curl "http://localhost:8080/api/orders?page=0&size=10"
```

## Testes

### Unitario + Integracao

```bash
mvn test
```

### Teste de Carga (Gatling)

1. Suba a aplicacao em outro terminal.
2. Execute:

```bash
mvn gatling:test
```

Resultados esperados: ~3400 requisições, 100% sucesso, latência média ~4ms.

## Estrutura de Pastas

```
src/
├── main/
│   ├── java/com/almcom/gerenciamentopedido/
│   │   ├── api/                 # Controllers + DTOs + Exception handlers
│   │   ├── application/         # Services + Mappers + Ports + Exceptions
│   │   ├── config/              # Configurações (RestTemplate, Scheduling)
│   │   ├── domain/              # Entidades de domínio (OrderItem, OrderStatus, Calculators)
│   │   ├── external/            # Simuladores de Sistema A e B
│   │   └── infrastructure/      # Persistence + Adapters
│   └── resources/               # application.yml, application-demo.yml
└── test/
    ├── java/com/almcom/
    │   ├── api/                 # Testes de integração
    │   ├── application/         # Testes unitários de service
    │   ├── domain/              # Testes unitários de calculadores
    │   └── load/                # Testes de carga (Gatling)
    └── resources/               # (vazio neste projeto)
```

## Stack Técnico

- **Framework:** Spring Boot 3.3.1
- **Linguagem:** Java 17+
- **Banco de Dados:** H2 (em memória)
- **ORM:** Hibernate / JPA
- **Validação:** Spring Validation
- **Testes:** JUnit 5 + Mockito
- **Carga:** Gatling 3.11.5
- **Documentação:** Springdoc OpenAPI / Swagger UI
