# TransactX – Distributed Transaction Processing System

A Java/Spring microservice project for exploring reliable event-driven payment
processing, asynchronous transaction workflows and operational visibility.

> **Development prototype:** adapted from the supplied FinCore Banking Platform
> source. See [attribution](ATTRIBUTION.md) and [changes](CHANGELOG.md).
> Not a production financial system. No real money should be processed with it.

## Architecture

```mermaid
flowchart LR
    Client --> GW[API Gateway :8080]
    GW --> PAY[Payment Service :8082]
    GW --> ACC[Account Service :8081]
    PAY -->|Account REST| ACC
    PAY -->|FX REST| FX[FX Service :8084]
    PAY --> PG[(Payment PostgreSQL)]
    PAY --> REDIS[(Redis)]
    PG -->|Transactional outbox| KAFKA[(Kafka + Avro)]
    KAFKA --> FRAUD[Fraud Detection :8083]
    FRAUD -->|Decision events| KAFKA
    KAFKA --> PAY
    KAFKA --> NOTIFY[Notification :8086]
    PAY --> OPS[Admin stalled-payment review]
```

## New extensions

### 1. Concurrent-safe payment initiation

The same `X-Idempotency-Key` is serialized across payment-service replicas by a
PostgreSQL transaction-scoped advisory lock. The existing database uniqueness
constraint remains in place. Request replays are checked against the initiating
JWT subject, source and target accounts, normalized amount/currency and payment
type. No additional outbox record is written for a valid replay.

| Request | Response |
| --- | --- |
| First valid submission | `201 Created` |
| Identical retry with the same key and subject | `200 OK`, existing payment |
| Same key with different payment details or subject | `409 Conflict` |

A key is global to the payment database. Clients should generate a fresh UUID
for each new payment. This extension protects initiation; it does not by itself
guarantee exactly-once cross-service balance mutations.

### 2. Stalled transaction review

An administrator can inspect PENDING and PROCESSING payments whose last update
is older than a specified threshold.

```http
GET /api/v1/payments/operations/stalled?olderThanMinutes=15&limit=50
Authorization: Bearer <admin-token>
```

Example response (illustrative):

```json
{
  "cutoff": "2026-01-01T11:45:00Z",
  "payments": [
    {"id":"ba81b71c-64f9-45dd-a365-40ad2dd5b3b0","status":"PENDING","updatedAt":"2026-01-01T11:30:00Z"}
  ],
  "truncated": false
}
```

The indexed, read-only query returns at most 200 records; the default is 50.
It deliberately does not automatically retry or reverse a transaction. See the
[operations runbook](docs/operations-runbook.md).

## Existing platform capabilities

| Service | Responsibility | HTTP |
| --- | --- | ---: |
| API Gateway | Routing, JWT checks, Redis rate limiting | 8080 |
| Account | Account lifecycle, balance operations, audit history | 8081 |
| Payment | Payment lifecycle, outbox, idempotency, processing locks | 8082 |
| Fraud detection | Rule-based risk evaluation and decision events | 8083 |
| FX | Currency conversion and provider fallback | 8084 |
| Notification | Email, push and SMS strategy adapters | 8086 |

The inherited architecture includes optimistic locking, event serialization with
Avro and Schema Registry, database-per-service, Redis, resilience policies,
Prometheus metrics and Kubernetes manifests. The design documents explain
[transactional outbox](docs/ADR-001-transactional-outbox-pattern.md) and
[hexagonal architecture](docs/ADR-002-hexagonal-architecture.md).

## Technology stack

Java 25, Spring Boot 4.0.3, Maven, PostgreSQL, Flyway, Kafka, Avro, Redis,
Redisson, Keycloak/OAuth2, Resilience4j, Micrometer, Prometheus, Grafana, Docker,
Kubernetes, JUnit and Testcontainers.

## Repository structure

```text
TransactX/
├── account-service/
├── api-gateway/
├── payment-service/          # New transaction safety and operations features
├── fraud-detection-service/
├── fx-service/
├── notification-service/
├── infrastructure/           # Compose, Keycloak realm and observability
├── k8s/                      # Deployment templates
├── docs/
├── scripts/check-domain.sh   # Standalone regression check
├── tests/
├── .github/
├── ATTRIBUTION.md
├── CHANGELOG.md
└── pom.xml
```

## Development setup

**Prerequisites:** Java 25 JDK, Maven 3.9+, Docker Engine/Desktop and Compose.

From the repository root:

```bash
docker compose -f infrastructure/docker-compose.yaml up -d
docker compose -f infrastructure/docker-compose.yaml ps
mvn clean package -DskipTests
```

Run services in separate terminals, e.g.:

```bash
mvn -pl account-service spring-boot:run
mvn -pl payment-service spring-boot:run
mvn -pl fraud-detection-service spring-boot:run
mvn -pl fx-service spring-boot:run
mvn -pl notification-service spring-boot:run
mvn -pl api-gateway spring-boot:run
```

Infrastructure defaults are for localhost development only. Configure provider
credentials via environment variables if enabling FX, email, push or SMS.
The inherited inter-service authentication and notification/provider settings
require configuration and end-to-end verification before a full workflow run.

| Infrastructure | Local endpoint |
| --- | --- |
| Keycloak | http://localhost:8180 |
| Schema Registry | http://localhost:8085 |
| Kafka | localhost:9092 |
| Redis | localhost:6379 |
| PostgreSQL databases | localhost:5432–5436 |
| Kafka UI | http://localhost:8090 |
| Prometheus | http://localhost:9090 |
| Grafana | http://localhost:3000 |
| Mailpit | http://localhost:8025 |

Keycloak imports a demo realm named `transactx`; the local users and demo
credentials are in `infrastructure/keycloak/realm-export.json`. Do not use
these credentials in any public or production deployment.

### Initiate a payment

Use a valid user JWT and accounts provisioned in the local Account Service.
The example IDs and token are placeholders.

```bash
curl -X POST http://localhost:8082/api/v1/payments \
  -H "Authorization: Bearer $USER_TOKEN" \
  -H "Content-Type: application/json" \
  -H "X-Idempotency-Key: 297ae3aa-fab4-4d67-ba7f-3bcaf1fd7c95" \
  -d '{"sourceAccountId":"SOURCE_ID","targetAccountId":"TARGET_ID","amount":100.00,"currency":"PLN","type":"INTERNAL_TRANSFER"}'
```

Send the same key and identical payload to test an idempotent replay. Change the
amount while keeping the key to test conflict handling.

```bash
curl -H "Authorization: Bearer $ADMIN_TOKEN" \
  "http://localhost:8082/api/v1/payments/operations/stalled?olderThanMinutes=15&limit=50"
```

## Testing

```bash
# New domain policies: no external dependencies or services
bash scripts/check-domain.sh

# Maven tests (Java 25 and Maven required)
mvn test
mvn verify
```

The dependency-free domain check passed 14 assertions. It covers same-request
replay, changed principal, amount, currency, account and type conflicts, terminal
state preservation, age cutoff and input boundaries. Maven unit and integration
tests are included but have not been executed in the adaptation environment.

## Container build

Build from the repository root so Maven can access the parent POM and sibling
Avro schemas:

```bash
docker build -f payment-service/Dockerfile -t transactx-payment-service:local .
```

Kubernetes manifests and CI workflows are included as templates; supply your
own registry, secrets, networking and service credentials and validate before
deploying.

## Limitations and source rights

- The original source and the full distributed stack are not independently
  validated. Full Maven compilation, Docker and integration verification remain
  to be run on a Java 25/Maven/Docker setup.
- Kafka outbox delivery can be repeated. This is not an assertion of exactly-once
  processing across independent databases or external HTTP calls.
- Service credentials, account authorization and ledger reconciliation need
  further hardening before any real financial use.
- No redistribution license was provided with the source archive. Check upstream
  permission before posting publicly or uploading a derivative to a third-party
  service. See [ATTRIBUTION.md](ATTRIBUTION.md).
