# OrderManagementSystem

A Maven-based REST API project demonstrating Spring Boot, Spring Data JPA, Hibernate ORM and an H2 in-memory database.

## Technology stack
- Java 17
- Spring Boot 3.5.7
- Spring Web
- Spring Data JPA / Hibernate
- H2 in-memory database
- Jakarta Bean Validation
- Maven

## Project structure

```text
src/main/java/com/example/ordermanagement
├── OrderManagementSystemApplication.java
├── controller
│   └── OrderController.java
├── dto
│   └── OrderRequest.java
├── entity
│   └── Order.java
├── exception
│   ├── GlobalExceptionHandler.java
│   └── ResourceNotFoundException.java
├── repository
│   └── OrderRepository.java
└── service
    └── OrderService.java
```

## Run the application

Prerequisites: JDK 17+ and Maven 3.6+.

```bash
mvn clean test
mvn spring-boot:run
```

Or import the folder as an existing Maven project in IntelliJ IDEA / Eclipse and run `OrderManagementSystemApplication`.

Base URL: `http://localhost:8080`

## CRUD endpoints

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/orders` | Create an order |
| GET | `/api/orders` | Get all orders |
| GET | `/api/orders/{id}` | Get order by ID |
| PUT | `/api/orders/{id}` | Update an order |
| DELETE | `/api/orders/{id}` | Delete an order |

### Create order request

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

The `status` field is optional; if omitted, it defaults to `CREATED`.

### Example cURL commands

Create:
```bash
curl -X POST http://localhost:8080/api/orders -H "Content-Type: application/json" -d "{\"orderNumber\":\"ORD-1001\",\"customerName\":\"Amit Sharma\",\"productName\":\"Laptop\",\"quantity\":2,\"unitPrice\":65000.00,\"status\":\"CREATED\"}"
```

Get all:
```bash
curl http://localhost:8080/api/orders
```

Get by ID:
```bash
curl http://localhost:8080/api/orders/1
```

Update:
```bash
curl -X PUT http://localhost:8080/api/orders/1 -H "Content-Type: application/json" -d "{\"orderNumber\":\"ORD-1001\",\"customerName\":\"Amit Sharma\",\"productName\":\"Laptop Pro\",\"quantity\":1,\"unitPrice\":72000.00,\"status\":\"CONFIRMED\"}"
```

Delete:
```bash
curl -X DELETE http://localhost:8080/api/orders/1
```

## H2 console

Open `http://localhost:8080/h2-console` while the application is running.

- JDBC URL: `jdbc:h2:mem:ordermanagementdb`
- User Name: `sa`
- Password: leave blank

The database is in memory. Data is lost when the application stops. Hibernate creates the schema at startup and drops it at shutdown (`create-drop`).

## Notes
- `OrderController` exposes all five CRUD operations.
- `OrderService` contains business logic and transaction boundaries.
- `OrderRepository` extends `JpaRepository`, which provides persistence operations.
- Hibernate maps the `Order` entity to the `customer_orders` table.
- Request validation returns HTTP 400 for invalid input.
- Missing order IDs return HTTP 404.
