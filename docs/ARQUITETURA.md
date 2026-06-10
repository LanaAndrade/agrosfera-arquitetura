# Documento Arquitetural — Agroesfera

**Global Solution 2026 — FIAP 3ESPS**  
**Disciplina:** Arquitetura Orientada a Serviço (SOA)  
**ODS 9 — Indústria, Inovação e Infraestrutura**

---

## 1. Visão Geral

O **Agroesfera** é uma plataforma de agricultura autônoma projetada para ambientes de cultivo controlado. A solução monitora variáveis ambientais (temperatura, umidade, umidade do solo, luminosidade) coletadas por sensores IoT, classifica automaticamente o status de cada leitura, gera alertas em situações de risco e aciona ciclos de irrigação de forma totalmente automatizada.

O projeto foi construído sob o paradigma de **Arquitetura Orientada a Serviços (SOA)** com microsserviços independentes, cada um com responsabilidade única, banco de dados próprio e API REST documentada.

---

## 2. Problema Abordado

A produção agrícola em ambientes controlados (estufas, fazendas verticais, habitats espaciais) enfrenta desafios críticos:

- Monitoramento manual é ineficiente e sujeito a falhas humanas
- Sem automação, falhas ambientais (solo seco, temperatura extrema) levam à perda de cultivos
- A ausência de um sistema integrado impede a tomada de decisão em tempo real

O Agroesfera resolve esses problemas conectando coleta de dados, geração de alertas e controle de irrigação em uma plataforma unificada e automatizada, com comunicação real entre os três serviços.

---

## 3. Diagrama da Arquitetura

```
┌─────────────────────────────────────────────────────────────────┐
│                        CLIENTE / OPERADOR                       │
│              (App Mobile, Painel Web, Postman/Swagger)          │
└────────────────────────┬────────────────────────────────────────┘
                         │ HTTP REST + JWT
          ┌──────────────┼──────────────┐
          │              │              │
          ▼              ▼              ▼
  ┌──────────────┐ ┌──────────────┐ ┌──────────────┐
  │   SENSOR     │ │  IRRIGATION  │ │    ALERT     │
  │   SERVICE    │ │   SERVICE    │ │   SERVICE    │
  │   :8081      │ │   :8082      │ │   :8083      │
  └──────┬───────┘ └──────▲───────┘ └──────┬───────┘
         │                │                │
         │  POST          │  POST          │
         │  /alerts/      │  /irrigation/  │
         │  internal      │  auto          │
         │                │                │
         └────────────────┼────────────────┘
                          │
              (comunicação síncrona entre serviços)

  Cada serviço possui:
  ├── API REST (Spring Boot)
  ├── Banco H2 em memória (isolado)
  ├── Autenticação JWT
  ├── Swagger/OpenAPI
  └── Spring Actuator (health/info/metrics)
```

**Fluxo de comunicação entre serviços:**
1. `sensor-service` → `alert-service` (POST /api/v1/alerts/internal) — quando WARNING/CRITICAL
2. `alert-service` → `irrigation-service` (POST /api/v1/irrigation/auto) — quando CRITICAL

---

## 4. Componentes do Sistema

### 4.1 sensor-service (porta 8081)

**Responsabilidade:** Ponto de entrada dos dados físicos do ambiente. Recebe leituras dos sensores IoT, persiste, classifica automaticamente o status e notifica o alert-service quando detecta anomalias.

**Regra de classificação:**
- `NORMAL` — todos os valores dentro dos limites ideais
- `WARNING` — temperatura > 35°C ou < 10°C; umidade < 30% ou > 85%; solo < 25%
- `CRITICAL` — temperatura > 40°C ou < 5°C; umidade < 20% ou > 95%; solo < 15%

**Endpoints principais:**
- `POST /api/v1/readings` — registrar leitura (role SENSOR ou ADMIN)
- `GET /api/v1/readings/anomalies` — listar leituras WARNING/CRITICAL
- `GET /api/v1/readings/sensor/{sensorId}` — histórico por sensor

---

### 4.2 alert-service (porta 8083)

**Responsabilidade:** Centraliza o gerenciamento de alertas ambientais. Recebe notificações automáticas do sensor-service, permite criação manual, e em alertas CRITICAL aciona automaticamente o irrigation-service. Gerencia o fluxo de resolução de cada alerta.

**Ciclo de vida de um alerta:**
```
OPEN → ACKNOWLEDGED → RESOLVED
```

**Endpoints principais:**
- `POST /api/v1/alerts/internal` — endpoint interno (sem JWT, chamado pelo sensor-service)
- `POST /api/v1/alerts/{id}/acknowledge` — operador reconhece o alerta
- `POST /api/v1/alerts/{id}/resolve` — registrar resolução com responsável e observações
- `GET /api/v1/alerts/summary` — contagem por status

---

### 4.3 irrigation-service (porta 8082)

**Responsabilidade:** Gerencia o ciclo de vida completo da irrigação por zona de cultivo. Recebe acionamentos automáticos do alert-service (em alertas CRITICAL) e permite agendamento manual pelo operador.

**Ciclo de vida de um ciclo de irrigação:**
```
SCHEDULED → RUNNING → COMPLETED
                    ↘ FAILED
    ↘ CANCELLED (de qualquer estado não-final)
```

**Regra de negócio:** Não é permitido agendar um novo ciclo para uma zona que já possui ciclo em estado `RUNNING`.

**Endpoints principais:**
- `POST /api/v1/irrigation` — agendar ciclo manualmente
- `POST /api/v1/irrigation/auto` — endpoint interno (sem JWT, chamado pelo alert-service)
- `POST /api/v1/irrigation/{id}/start` — iniciar
- `POST /api/v1/irrigation/{id}/complete` — concluir com dados reais
- `POST /api/v1/irrigation/{id}/cancel` — cancelar

---

## 5. Fluxo da Solução

### Fluxo principal: leitura crítica com automação completa

```
1. Sensor ESP32 envia leitura → POST /api/v1/readings (sensor-service)
2. sensor-service persiste a leitura e executa evaluateStatus()
3. Se status = WARNING ou CRITICAL:
   sensor-service chama POST /api/v1/alerts/internal (alert-service)
4. alert-service persiste o alerta com status OPEN
5. Se severity = CRITICAL:
   alert-service chama POST /api/v1/irrigation/auto (irrigation-service)
6. irrigation-service cria ciclo com status SCHEDULED e triggerType=SENSOR_ALERT
7. Operador consulta alertas abertos → GET /api/v1/alerts/status/OPEN
8. Operador inicia irrigação → POST /api/v1/irrigation/{id}/start
9. Irrigação concluída → POST /api/v1/irrigation/{id}/complete
10. Operador resolve o alerta → POST /api/v1/alerts/{id}/resolve
```

---

## 6. Comunicação Entre Serviços

### Comunicação síncrona (HTTP REST) — sensor-service → alert-service

Quando o sensor-service detecta uma leitura com status `WARNING` ou `CRITICAL`, faz uma chamada síncrona ao alert-service:

```
POST http://localhost:8083/api/v1/alerts/internal
Content-Type: application/json

{
  "sensorId": "ESP32-001",
  "location": "Zona-A",
  "status": "CRITICAL",
  "temperature": 42.0,
  "humidity": 15.0,
  "soilMoisture": 10.0
}
```

### Comunicação síncrona (HTTP REST) — alert-service → irrigation-service

Quando o alert-service recebe um alerta com severity `CRITICAL`, aciona automaticamente o irrigation-service:

```
POST http://localhost:8082/api/v1/irrigation/auto
Content-Type: application/json

{
  "zoneId": "Zona-A",
  "location": "Zona-A",
  "plannedDurationSeconds": 300,
  "triggerType": "SENSOR_ALERT",
  "triggeredBySensor": "ESP32-001",
  "soilMoistureBefore": 10.0
}
```

### Estratégia de Retry/Fallback

Ambas as comunicações inter-serviços utilizam o padrão **Best-Effort com Fallback Silencioso**:

- Se o serviço de destino estiver indisponível, o serviço de origem **loga um warning** e **não propaga o erro**
- A operação principal (salvar leitura / salvar alerta) nunca é interrompida por falha em um serviço dependente
- Isso garante isolamento e disponibilidade da operação principal

```java
// Padrão de fallback aplicado em sensor-service e alert-service
try {
    restTemplate.postForEntity(url, payload, Void.class);
    log.info("[SERVICE->TARGET] Notificacao enviada com sucesso");
} catch (Exception e) {
    log.warn("[SERVICE->TARGET] Fallback - servico indisponivel: {}", e.getMessage());
    // Nao propaga a excecao — operacao principal nao e afetada
}
```

---

## 7. Estratégia de Segurança

### Mecanismo: JWT (JSON Web Token)

Todos os serviços implementam autenticação via **JWT Bearer Token** com Spring Security.

**Fluxo de autenticação:**
```
1. POST /api/v1/auth/login → retorna token JWT (24h de validade)
2. Requisições subsequentes: Authorization: Bearer <token>
3. JwtAuthenticationFilter valida o token a cada requisição
4. Spring Security aplica autorização por role
```

### Proteção de Endpoints

| Serviço | Endpoint | Controle |
|---------|----------|----|
| sensor-service | POST /readings | Role SENSOR ou ADMIN |
| sensor-service | GET /readings/** | Role ADMIN apenas |
| alert-service | POST /alerts/internal | Público (rede interna) |
| alert-service | Demais endpoints | Autenticado |
| irrigation-service | POST /irrigation/auto | Público (rede interna) |
| irrigation-service | Demais endpoints | Autenticado |

### Endpoints públicos (intencionalmente)
- `/api/v1/auth/login` — geração de token
- `/actuator/health` e `/actuator/info` — monitoramento
- `/swagger-ui/**` e `/api-docs/**` — documentação
- `/h2-console/**` — desenvolvimento
- `POST /api/v1/alerts/internal` — comunicação inter-serviços (sensor → alert)
- `POST /api/v1/irrigation/auto` — comunicação inter-serviços (alert → irrigation)

---

## 8. Tratamento de Erros

Todos os serviços implementam um `GlobalExceptionHandler` com `@RestControllerAdvice` que padroniza todas as respostas de erro no formato:

```json
{
  "success": false,
  "message": "Descrição do erro",
  "data": null,
  "timestamp": "2026-06-09T10:30:00"
}
```

### Diferenciação de erros

| Tipo | Exceção | HTTP Status | Descrição |
|------|---------|-------------|-----------|
| Validação de campo | `MethodArgumentNotValidException` | 400 | Retorna mapa campo→mensagem |
| Recurso não encontrado | `ResourceNotFoundException` | 404 | Erro de negócio |
| Regra de negócio violada | `BusinessException` | 422 | Ex.: zona com ciclo ativo |
| Credenciais inválidas | `BadCredentialsException` | 401 | Login incorreto |
| Acesso negado | `AccessDeniedException` | 403 | Role insuficiente |
| Erro técnico | `Exception` | 500 | Mensagem genérica (sem stack no corpo) |

---

## 9. Observabilidade

### Health Check (Spring Actuator)

Cada serviço expõe:
- `GET /actuator/health` — status de saúde com detalhes (DB, disco)
- `GET /actuator/info` — metadados do serviço
- `GET /actuator/metrics` — métricas básicas (JVM, HTTP requests)

### Logs Estruturados

Padrão de log configurado em todos os serviços:
```
2026-06-09 10:30:00 [http-nio-8081-exec-1] INFO  [traceId] br.com.agroesfera.sensor.service.SensorReadingService - [SENSOR] Leitura registrada | sensor=ESP32-001 location=Zona-A status=CRITICAL
```

**Tags de log por domínio:**
- `[SENSOR]` — sensor-service: leituras
- `[SENSOR->ALERT]` — sensor notifica alert-service
- `[ALERT]` — alert-service: alertas
- `[ALERT->IRRIGATION]` — alert notifica irrigation-service
- `[IRRIGATION]` — irrigation-service: ciclos
- `[AUTH]` — autenticação
- `[JWT]` — validação de token
- `[VALIDATION]` — erros de validação
- `[ERROR]` — erros técnicos

### Rastreabilidade

O campo `%X{traceId}` no padrão de log permite correlação de requisições. Para rastreabilidade distribuída completa, o sistema pode ser integrado com **Zipkin** ou **OpenTelemetry** (extensão futura).

---

## 10. Visão de Escalabilidade e Resiliência

### Escalabilidade

| Aspecto | Estratégia atual | Evolução possível |
|---------|-----------------|---------------------|
| Banco de dados | H2 em memória (dev) | PostgreSQL por serviço |
| Deploy | Local / JAR único | Docker + Kubernetes |
| Descoberta de serviços | URLs fixas em properties | Spring Cloud Eureka / Consul |
| Comunicação | HTTP síncrono | Kafka (assíncrono) para maior resiliência |
| Balanceamento | N/A | Nginx / Spring Cloud LoadBalancer |

### Resiliência

- **Fallback em sensor-service:** falha do alert-service não interrompe a coleta de dados
- **Fallback em alert-service:** falha do irrigation-service não interrompe o registro de alertas
- **Isolamento de banco:** cada serviço tem banco próprio; falha em um não afeta os demais
- **Stateless:** ausência de sessão HTTP permite múltiplas instâncias sem conflito
- **Health checks:** permitem que orquestradores (K8s) detectem e reiniciem serviços não-saudáveis

### Justificativas das Decisões Arquiteturais

| Decisão | Justificativa |
|---------|---------------|
| 3 microsserviços independentes | Separação de responsabilidades, implantação e escala independentes |
| Comunicação encadeada síncrona | sensor→alert→irrigation reflete o fluxo real de resposta a uma anomalia |
| H2 em memória | Simplicidade de execução (sem instalação de banco), ideal para avaliação acadêmica |
| JWT stateless | Elimina necessidade de sessão centralizada, suporta múltiplas instâncias |
| Endpoints internos sem JWT | Comunicação entre serviços não deve depender de token externo; isolamento de rede é suficiente |
| Fallback silencioso duplo | Garante disponibilidade das operações principais mesmo com falha em serviços dependentes |
| Spring Actuator | Observabilidade out-of-the-box sem configuração adicional |
| OpenAPI/Swagger | Documentação viva, testável diretamente no browser |
