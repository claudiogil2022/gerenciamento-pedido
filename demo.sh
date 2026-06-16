#!/bin/bash
# Script para demonstrar a integração completa do serviço

set -e

echo "=========================================="
echo "Gerenciamento de Pedidos - Demo Completa"
echo "=========================================="
echo ""

# Cores para output
GREEN='\033[0;32m'
BLUE='\033[0;34m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

echo -e "${BLUE}1. Iniciando aplicação em modo demo (Sistema A + Sistema B)...${NC}"
echo "   Sistema A enviará pedidos a cada 5 segundos"
echo "   Sistema B consultará pedidos a cada 8 segundos"
echo ""

mvn spring-boot:run -Dspring-boot.run.arguments="--spring.profiles.active=demo" &
SERVER_PID=$!

echo -e "${YELLOW}Aguardando inicialização da aplicação (15 segundos)...${NC}"
sleep 15

echo ""
echo -e "${BLUE}2. Testando via cURL - Criar pedido manual${NC}"
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "externalOrderId": "MANUAL-TEST-001",
    "items": [
      {
        "sku": "SKU-MANUAL",
        "unitPrice": 49.99,
        "quantity": 2
      }
    ]
  }' 2>/dev/null | jq .
echo ""

echo -e "${BLUE}3. Consultando pedido criado${NC}"
sleep 2
curl http://localhost:8080/api/orders/external/MANUAL-TEST-001 2>/dev/null | jq .
echo ""

echo -e "${BLUE}4. Listando todos os pedidos (Sistema B consultaria assim)${NC}"
sleep 2
curl "http://localhost:8080/api/orders?page=0&size=5" 2>/dev/null | jq '.content[0]'
echo ""

echo -e "${GREEN}Demo concluída!${NC}"
echo -e "${YELLOW}Abra http://localhost:8080/swagger-ui/index.html para testar manualmente${NC}"
echo ""
echo "Logs do Sistema A e B estão em execução acima."
echo "Pressione Ctrl+C para encerrar."

# Aguarda SIGINT
trap "kill $SERVER_PID" EXIT
wait

