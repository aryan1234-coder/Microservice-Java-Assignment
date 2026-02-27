# Koerber Java Microservices Assignment

Spring Boot microservices for inventory and order management with inter-service REST communication, H2 in-memory database, and Liquibase-based schema automation.

## Overview
This repository contains two Spring Boot microservices:
- `inventory-service` (port 8081) — manages product batches and expiry dates
- `order-service` (port 8082) — places orders and reserves inventory using FEFO (First Expired First Out)

Both services use H2 in-memory databases and Liquibase changelogs to auto-create schema and load sample CSV data on startup.

---

## 1) Project setup instructions

### Prerequisites
- Java 17+
- Maven 3.6+
- Optional: IntelliJ IDEA / VS Code for development

### Clone the repository
```powershell
cd C:\Users\Aryan Sachan\Downloads
git clone <your-repo-url> "Microservices Assignment"
cd "Microservices Assignment"
```

### Build the project
```powershell
mvn clean install -DskipTests
```
This compiles both modules and packages artifacts.

### Run services (development)
Open two terminals.

Terminal 1 — Inventory Service (port 8081):
```powershell
cd C:\Users\Aryan Sachan\Downloads\Microservices Assignment\inventory-service
mvn spring-boot:run
```

Terminal 2 — Order Service (port 8082):
```powershell
cd C:\Users\Aryan Sachan\Downloads\Microservices Assignment\order-service
mvn spring-boot:run
```

Services can also be started from the parent project using `-pl`:
```powershell
# Start inventory
mvn -pl inventory-service -am spring-boot:run
# Start order
mvn -pl order-service -am spring-boot:run
```

### Access H2 Console (for debugging)
- Inventory service H2 console: http://localhost:8081/h2-console
- Order service H2 console: http://localhost:8082/h2-console

JDBC URLs (example):
- Inventory: `jdbc:h2:mem:inventorydb;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE`
- Order: `jdbc:h2:mem:orderdb;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE`

Configuration is in each service's `src/main/resources/application.yml`.

---

## 2) API documentation

Base URLs:
- Inventory Service: `http://localhost:8081`
- Order Service: `http://localhost:8082`

All endpoints use JSON.

### Inventory Service

1) GET /api/inventory/{productId}
- Description: Returns inventory batches for a product, sorted by expiry date (earliest first).
- Request example:
```
GET http://localhost:8081/api/inventory/1005
```
- Successful response (200):
```json
{
  "productId": 1005,
  "productName": "Smartwatch",
  "batches": [
    {"batchId": 5, "quantity": 39, "expiryDate": "2026-03-31"},
    {"batchId": 7, "quantity": 40, "expiryDate": "2026-04-24"},
    {"batchId": 2, "quantity": 52, "expiryDate": "2026-05-30"}
  ]
}
```

2) POST /api/inventory/update
- Description: Update a batch quantity (positive to add, negative to reserve).
- Request example:
```json
POST http://localhost:8081/api/inventory/update
Content-Type: application/json

{
  "batchId": 9,
  "quantityChange": -3
}
```
- Successful response (200):
```json
{
  "batchId": 9,
  "productId": 1002,
  "newQuantity": 26,
  "quantityChanged": -3,
  "status": "SUCCESS",
  "message": "Inventory updated successfully. Batch 9 quantity changed from 29 to 26"
}
```
- Error responses: 400 Bad Request (batch not found, insufficient inventory).

### Order Service

1) POST /api/order
- Description: Place an order; the service will consult Inventory Service, select FEFO batch(es) and reserve inventory.
- Request example:
```json
POST http://localhost:8082/api/order
Content-Type: application/json

{
  "productId": 1002,
  "quantity": 3
}
```
- Successful response (200):
```json
{
  "orderId": 11,
  "productId": 1002,
  "productName": "Smartphone",
  "quantity": 3,
  "status": "PLACED",
  "reservedFromBatchIds": [9],
  "message": "Order placed. Inventory reserved."
}
```
- Error responses: 400/500 with meaningful message (insufficient inventory, product not found, inventory service error).

---

## 3) Testing instructions

### Run all tests (unit + integration)
From project root:
```powershell
mvn test
```

### Run module tests only
```powershell
# Inventory tests
mvn -pl inventory-service test

# Order tests
mvn -pl order-service test
```

### Integration / Manual testing (quick checks)
1. Start Inventory and Order services as described in setup.
2. Verify inventory data loaded by Liquibase by calling:
```powershell
curl http://localhost:8081/api/inventory/1002
```
3. Place an order:
```powershell
curl -X POST "http://localhost:8082/api/order" -H "Content-Type: application/json" -d '{"productId":1002,"quantity":3}'
```
4. Verify inventory updated:
```powershell
curl http://localhost:8081/api/inventory/1002
```

### Running a single test class (example)
```powershell
mvn -Dtest=com.koerber.order.service.OrderServiceTest test
```

### Troubleshooting
- If endpoints still return old behaviour (void), run:
```powershell
mvn clean install -DskipTests
# restart services
mvn -pl inventory-service spring-boot:run
mvn -pl order-service spring-boot:run
```
- Check logs for Liquibase messages to confirm CSV data load
- Use H2 console to inspect tables

---

## Additional notes
- Sample CSV data for inventory and orders is located in each module under `src/main/resources/db/changelog/data/`.
- Liquibase master changelogs are under `src/main/resources/db/changelog/`.
- The project follows the Factory Pattern in the inventory module and is designed for extensibility.

---
