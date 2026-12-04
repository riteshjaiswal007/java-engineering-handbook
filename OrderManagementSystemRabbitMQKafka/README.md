# OrderManagementSystem — Spring Boot + JPA + RabbitMQ + Kafka

An advanced learning project demonstrating REST CRUD APIs, Hibernate/JPA persistence, an H2 in-memory database, RabbitMQ, Kafka, an Outbox publisher, retry/DLQ handling and consumer idempotency.

## Stack
- Java 17, Maven
- Spring Boot 3.5.7
- Spring Web, Validation, Actuator
- Spring Data JPA + Hibernate
- H2 in-memory database
- Spring AMQP + RabbitMQ
- Spring Kafka + Apache Kafka
- Docker Compose
- JUnit 5

## Architecture

`REST Controller -> Order Service -> H2 (Order + Outbox in one DB transaction)`

The scheduled Outbox publisher independently publishes each event to:
- RabbitMQ exchange `orders.exchange`, routing key `orders.event`, queue `orders.queue`
- Kafka topic `orders.events`

Both transports receive every order event. RabbitMQ consumer and Kafka consumer process independently. Each consumer has its own idempotency key `(consumer_name, event_id)`.

## Why the Outbox pattern?
The order row and its outbox row are saved in the same database transaction. A separate publisher retries any outbox row that has not yet been confirmed by RabbitMQ and/or Kafka. Separate published flags mean that if RabbitMQ succeeds and Kafka fails, the next poll retries Kafka without intentionally resending RabbitMQ.

This is an **at-least-once** design, not exactly-once delivery. A process can crash after a broker accepted a message but before the published flag is committed; duplicate delivery is therefore possible. Consumers should remain idempotent. The sample consumer demonstrates event-ID deduplication.

## Start dependencies

From the project root:

```bash
docker compose up -d
docker compose ps
```

- RabbitMQ management UI: http://localhost:15672 (guest / guest)
- Kafka bootstrap: localhost:9092

Wait until both containers are healthy.

## Run the Spring Boot application

Prerequisites: JDK 17 and Maven 3.6+.

```bash
mvn clean test
mvn spring-boot:run
```

Or import as an existing Maven project in IntelliJ IDEA / Eclipse and run `OrderManagementSystemApplication`.

Application: http://localhost:8080

H2 console: http://localhost:8080/h2-console
- JDBC URL: `jdbc:h2:mem:ordermanagementdb`
- Username: `sa`
- Password: blank

Actuator health: http://localhost:8080/actuator/health

## REST API

Base path: `/api/orders`

| Method | Path | Purpose |
|---|---|---|
| POST | `/api/orders` | Create order |
| GET | `/api/orders` | List all orders |
| GET | `/api/orders/{id}` | Get order by ID |
| GET | `/api/orders/status/{status}` | Filter by status |
| PUT | `/api/orders/{id}` | Replace editable order fields |
| PATCH | `/api/orders/{id}/cancel` | Cancel order |
| DELETE | `/api/orders/{id}` | Delete order |

### Example create request

```http
POST http://localhost:8080/api/orders
Content-Type: application/json
```

```json
{
  "orderNumber": "ORD-1001",
  "customerName": "Amit Sharma",
  "productName": "Laptop",
  "quantity": 2,
  "unitPrice": 65000.00,
  "status": "CREATED"
}
```

### cURL examples

```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{"orderNumber":"ORD-1001","customerName":"Amit Sharma","productName":"Laptop","quantity":2,"unitPrice":65000.00,"status":"CREATED"}'

curl http://localhost:8080/api/orders
curl http://localhost:8080/api/orders/1
curl http://localhost:8080/api/orders/status/CREATED

curl -X PUT http://localhost:8080/api/orders/1 \
  -H "Content-Type: application/json" \
  -d '{"orderNumber":"ORD-1001","customerName":"Amit Sharma","productName":"Laptop Pro","quantity":1,"unitPrice":72000.00,"status":"CONFIRMED"}'

curl -X PATCH http://localhost:8080/api/orders/1/cancel
curl -X DELETE http://localhost:8080/api/orders/1
```

## Messaging and reliability

### RabbitMQ
- Durable direct exchange, durable queue and binding.
- Publisher confirms enabled; the Outbox publisher waits for broker acknowledgement.
- Listener retries up to 3 attempts with exponential backoff.
- After retries, rejected messages are routed to `orders.dlq` via `orders.dlx`.
- Inspect queue messages and DLQ in the management UI.

### Kafka
- Topic `orders.events` is created with 3 partitions and one replica for local development.
- Producer uses `acks=all` and idempotent producer configuration.
- Consumer group: `order-management-consumer`.
- `@RetryableTopic` retries up to 3 attempts and routes exhausted messages to `orders.events-dlt`.
- The DLT handler currently logs the event; replace it with durable alerting or remediation.

## Important production considerations
This is an advanced local/demo baseline, not a turnkey production deployment:
1. H2 is in-memory; data is lost on application restart. Use PostgreSQL/MySQL in production.
2. The scheduled outbox poller is designed for a single app instance. For multiple instances, add row claiming/locking (for example `SELECT ... FOR UPDATE SKIP LOCKED`) or a distributed scheduler.
3. Publisher confirms reduce uncertainty but cannot create a distributed atomic transaction across H2, RabbitMQ and Kafka. Duplicates remain possible; consumers must be idempotent.
4. Use a durable production database, schema migrations (Flyway/Liquibase), secrets management, TLS/SASL, broker authentication, monitoring and retention policies.
5. The sample consumer stores processed event IDs as a demonstration. Put real downstream business effects in the same transaction as the idempotency record.

## Project packages

```text
com.example.ordermanagement
├── config        # RabbitMQ and Kafka configuration
├── controller    # REST endpoints
├── dto           # Request and response objects
├── entity        # JPA entities, outbox and processed-event records
├── exception     # Global exception handling
├── messaging     # Event model and broker consumers
├── repository    # Spring Data repositories
└── service       # Order logic, outbox publishing, consumer idempotency
```

## Postman
Import `OrderManagementSystem.postman_collection.json` from the project root. Collection variable `baseUrl` defaults to `http://localhost:8080`.

Suggested test order: Create -> Get all -> Get by ID -> Update -> Filter by status -> Cancel -> Delete. After creating/updating/cancelling/deleting, inspect logs and both broker queues/topics to see event delivery.
