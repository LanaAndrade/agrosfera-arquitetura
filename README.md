# 🌱 Agrosfera — Plataforma Inteligente de Agricultura Autônoma

**Global Solution 2026 — FIAP 3ESPS — Arquitetura Orientada a Serviço (SOA)**  
**ODS 9 — Indústria, Inovação e Infraestrutura**  
**Professora:** Damiana Costa

---

## 👥 Integrantes

| Nome | RM |
|------|-----|
| Caio Freitas | RM553190 |
| Caio Hideki | RM553630 |
| Jorge Booz | RM552700 |
| Mateus Tibão | RM553267 |
| Lana Andrade | RM552596 |

---

## 📌 Sobre o Projeto

O **Agrosfera** é uma plataforma inteligente de agricultura autônoma para ambientes de cultivo controlado (estufas, habitats espaciais, fazendas urbanas). Monitora variáveis ambientais em tempo real, classifica automaticamente o status de cada sensor, aciona alertas e gerencia ciclos de irrigação.

A solução é composta por **três microsserviços independentes** que se comunicam de forma síncrona via HTTP REST.

---

## 🏗️ Arquitetura

```mermaid
graph LR
    IOT["⚡ IoT / ESP32"]

    IOT -->|"POST /api/v1/readings"| SS

    SS["sensor-service\n:8081"]
    AS["alert-service\n:8083"]
    IS["irrigation-service\n:8082"]

    SS -->|"POST /alerts/internal\n(WARNING ou CRITICAL)"| AS
    AS -->|"POST /irrigation/auto\n(CRITICAL)"| IS
```

### Fluxo de Automação

```mermaid
sequenceDiagram
    actor ESP32 as ESP32 / Sensor
    participant SS as sensor-service :8081
    participant AS as alert-service :8083
    participant IS as irrigation-service :8082
    actor OP as Operador

    ESP32->>+SS: POST /api/v1/readings
    SS->>SS: evaluateStatus() → CRITICAL
    SS->>+AS: POST /api/v1/alerts/internal
    AS->>AS: persiste alerta OPEN
    AS->>+IS: POST /api/v1/irrigation/auto
    IS-->>-AS: 201 Created (SCHEDULED)
    AS-->>-SS: 200 OK
    SS-->>-ESP32: 201 Created

    OP->>AS: GET /api/v1/alerts/status/OPEN
    AS-->>OP: lista de alertas abertos

    OP->>IS: POST /api/v1/irrigation/{id}/start
    IS-->>OP: ciclo RUNNING

    OP->>IS: POST /api/v1/irrigation/{id}/complete
    IS-->>OP: ciclo COMPLETED

    OP->>AS: POST /api/v1/alerts/{id}/resolve
    AS-->>OP: alerta RESOLVED
```

### Ciclo de Vida — Alerta

```mermaid
stateDiagram-v2
    [*] --> OPEN : alerta criado (automático ou manual)
    OPEN --> ACKNOWLEDGED : operador reconhece
    ACKNOWLEDGED --> RESOLVED : operador resolve
    OPEN --> RESOLVED : resolução direta
```

### Ciclo de Vida — Irrigação

```mermaid
stateDiagram-v2
    [*] --> SCHEDULED : ciclo agendado (manual ou SENSOR_ALERT)
    SCHEDULED --> RUNNING : operador inicia
    RUNNING --> COMPLETED : irrigação concluída
    RUNNING --> FAILED : falha durante execução
    SCHEDULED --> CANCELLED : cancelamento
    RUNNING --> CANCELLED : cancelamento
```

### Serviços

| Serviço | Porta | Responsabilidade |
|---------|-------|--------------------|
| `sensor-service` | 8081 | Recebe e armazena leituras dos sensores IoT. Classifica automaticamente o status (NORMAL/WARNING/CRITICAL) e notifica o alert-service em caso de anomalia. |
| `alert-service` | 8083 | Recebe alertas automáticos do sensor-service e permite criação manual. Em alertas CRITICAL, aciona automaticamente o irrigation-service. Gerencia o fluxo OPEN → ACKNOWLEDGED → RESOLVED. |
| `irrigation-service` | 8082 | Gerencia ciclos de irrigação (agendamento, início, conclusão, cancelamento). Recebe acionamentos automáticos do alert-service e permite agendamento manual. Controla o ciclo de vida de cada zona de cultivo. |

---

## ⚙️ Tecnologias

- **Java 17** + **Spring Boot 3.2.5**
- **Spring Data JPA** — persistência
- **H2** — banco em memória (sem configuração)
- **Spring Security** + **JWT (jjwt 0.12.5)** — autenticação e autorização
- **Springdoc OpenAPI 2.5.0** — documentação Swagger
- **Spring Actuator** — health check e observabilidade
- **Lombok** — redução de boilerplate
- **Maven** — build

---

## 🚀 Como Executar

### Pré-requisitos

- Java 17+
- Maven 3.8+

### Passo a passo

Abra **três terminais** e execute cada serviço:

**Terminal 1 — Sensor Service (porta 8081)**
```bash
cd sensor-service
mvn spring-boot:run
```

**Terminal 2 — Irrigation Service (porta 8082)**
```bash
cd irrigation-service
mvn spring-boot:run
```

**Terminal 3 — Alert Service (porta 8083)**
```bash
cd alert-service
mvn spring-boot:run
```

> Cada serviço sobe de forma independente. A comunicação entre eles ocorre em tempo de execução.
> **Ordem recomendada:** subir irrigation-service antes do alert-service, pois o alert-service chama o irrigation-service automaticamente em alertas CRITICAL.

---

## 🔐 Autenticação

Todos os endpoints (exceto `/api/v1/auth/login`, `/actuator/health` e endpoints internos) exigem **JWT Bearer Token**.

### Obter token

```http
POST /api/v1/auth/login
Content-Type: application/json

{
  "username": "admin",
  "password": "admin123"
}
```

**Usuários disponíveis em cada serviço:**

| Usuário | Senha | Role |
|---------|-------|------|
| `admin` | `admin123` | ADMIN |
| `sensor` | `sensor123` | SENSOR (apenas sensor-service) |

**Usar o token:**
```http
Authorization: Bearer <token_retornado>
```

---

## 📡 Endpoints

### sensor-service (`:8081`)

| Método | Endpoint | Acesso | Descrição |
|--------|----------|--------|-----------|
| POST | `/api/v1/auth/login` | Público | Autenticar |
| POST | `/api/v1/readings` | SENSOR, ADMIN | Registrar leitura |
| GET | `/api/v1/readings` | ADMIN | Listar todas as leituras |
| GET | `/api/v1/readings/{id}` | ADMIN | Buscar por ID |
| GET | `/api/v1/readings/sensor/{sensorId}` | ADMIN | Buscar por sensor |
| GET | `/api/v1/readings/anomalies` | ADMIN | Listar anomalias (WARNING/CRITICAL) |
| GET | `/api/v1/readings/range?start=&end=` | ADMIN | Buscar por intervalo de data |
| DELETE | `/api/v1/readings/{id}` | ADMIN | Remover leitura |
| GET | `/actuator/health` | Público | Health check |

### irrigation-service (`:8082`)

| Método | Endpoint | Acesso | Descrição |
|--------|----------|--------|-----------|
| POST | `/api/v1/auth/login` | Público | Autenticar |
| POST | `/api/v1/irrigation` | Autenticado | Agendar ciclo manualmente |
| POST | `/api/v1/irrigation/auto` | **Interno** (sem token) | Receber acionamento automático do alert-service |
| POST | `/api/v1/irrigation/{id}/start` | Autenticado | Iniciar ciclo |
| POST | `/api/v1/irrigation/{id}/complete` | Autenticado | Concluir ciclo |
| POST | `/api/v1/irrigation/{id}/cancel` | Autenticado | Cancelar ciclo |
| GET | `/api/v1/irrigation` | Autenticado | Listar ciclos |
| GET | `/api/v1/irrigation/{id}` | Autenticado | Buscar por ID |
| GET | `/api/v1/irrigation/zone/{zoneId}` | Autenticado | Filtrar por zona |
| GET | `/api/v1/irrigation/status/{status}` | Autenticado | Filtrar por status |
| GET | `/actuator/health` | Público | Health check |

### alert-service (`:8083`)

| Método | Endpoint | Acesso | Descrição |
|--------|----------|--------|-----------|
| POST | `/api/v1/auth/login` | Público | Autenticar |
| POST | `/api/v1/alerts/internal` | **Interno** (sem token) | Receber do sensor-service |
| POST | `/api/v1/alerts` | Autenticado | Criar alerta manual |
| GET | `/api/v1/alerts` | Autenticado | Listar alertas |
| GET | `/api/v1/alerts/summary` | Autenticado | Resumo por status |
| GET | `/api/v1/alerts/{id}` | Autenticado | Buscar por ID |
| GET | `/api/v1/alerts/status/{status}` | Autenticado | Filtrar por status |
| GET | `/api/v1/alerts/sensor/{sensorId}` | Autenticado | Filtrar por sensor |
| POST | `/api/v1/alerts/{id}/acknowledge` | Autenticado | Reconhecer alerta |
| POST | `/api/v1/alerts/{id}/resolve` | Autenticado | Resolver alerta |
| GET | `/actuator/health` | Público | Health check |

---

## 📚 Documentação Swagger

Após subir cada serviço, acesse:

| Serviço | Swagger UI |
|---------|-----------|
| sensor-service | http://localhost:8081/swagger-ui.html |
| irrigation-service | http://localhost:8082/swagger-ui.html |
| alert-service | http://localhost:8083/swagger-ui.html |

---

## 🗄️ Console H2

| Serviço | Console H2 |
|---------|-----------|
| sensor-service | http://localhost:8081/h2-console (JDBC: `jdbc:h2:mem:sensordb`) |
| irrigation-service | http://localhost:8082/h2-console (JDBC: `jdbc:h2:mem:irrigationdb`) |
| alert-service | http://localhost:8083/h2-console (JDBC: `jdbc:h2:mem:alertdb`) |

---

## 🔍 Exemplo de Fluxo Completo

### 1. Login no sensor-service
```bash
curl -X POST http://localhost:8081/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}'
```

### 2. Registrar leitura crítica (dispara alerta + irrigação automática)
```bash
curl -X POST http://localhost:8081/api/v1/readings \
  -H "Authorization: Bearer <TOKEN>" \
  -H "Content-Type: application/json" \
  -d '{
    "sensorId": "ESP32-001",
    "location": "Zona-A",
    "temperature": 42.0,
    "humidity": 15.0,
    "soilMoisture": 10.0,
    "luminosity": 800.0
  }'
```
> O sensor-service classifica como `CRITICAL` → notifica o alert-service → alert-service cria alerta OPEN e aciona automaticamente o irrigation-service para a zona afetada.

### 3. Verificar alertas abertos
```bash
curl http://localhost:8083/api/v1/alerts/status/OPEN \
  -H "Authorization: Bearer <TOKEN_ALERT_SERVICE>"
```

### 4. Verificar ciclo de irrigação criado automaticamente
```bash
curl http://localhost:8082/api/v1/irrigation/status/SCHEDULED \
  -H "Authorization: Bearer <TOKEN_IRRIG_SERVICE>"
```

### 5. Iniciar o ciclo de irrigação
```bash
curl -X POST http://localhost:8082/api/v1/irrigation/1/start \
  -H "Authorization: Bearer <TOKEN_IRRIG_SERVICE>"
```

### 6. Concluir o ciclo
```bash
curl -X POST http://localhost:8082/api/v1/irrigation/1/complete \
  -H "Authorization: Bearer <TOKEN_IRRIG_SERVICE>" \
  -H "Content-Type: application/json" \
  -d '{"actualDurationSeconds": 280, "soilMoistureAfter": 55.0, "waterVolumeLiters": 12.5}'
```

### 7. Resolver o alerta
```bash
curl -X POST http://localhost:8083/api/v1/alerts/1/resolve \
  -H "Authorization: Bearer <TOKEN_ALERT_SERVICE>" \
  -H "Content-Type: application/json" \
  -d '{"resolvedBy": "operador-01", "resolutionNotes": "Irrigacao concluida, solo normalizado."}'
```

---

## 🏥 Health Check

```bash
curl http://localhost:8081/actuator/health
curl http://localhost:8082/actuator/health
curl http://localhost:8083/actuator/health
```

---

## 📁 Estrutura do Repositório

```
agrosfera/
├── sensor-service/
│   ├── src/main/java/br/com/agrosfera/sensor/
│   │   ├── controller/     # AuthController, SensorReadingController
│   │   ├── service/        # SensorReadingService
│   │   ├── repository/     # SensorReadingRepository
│   │   ├── model/          # SensorReading
│   │   ├── dto/            # SensorReadingDTO, ApiResponse, AuthDTO
│   │   ├── exception/      # GlobalExceptionHandler, exceções
│   │   ├── security/       # JwtTokenProvider, JwtAuthenticationFilter
│   │   └── config/         # SecurityConfig, OpenApiConfig
│   └── src/main/resources/application.properties
│
├── irrigation-service/
│   └── (mesma estrutura — pacote irrigation)
│
├── alert-service/
│   └── (mesma estrutura — pacote alert)
│
├── docs/
│   └── ARQUITETURA.md
│
└── README.md
```
