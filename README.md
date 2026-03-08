# Spring Bank Microservices - Complete Setup Guide

## Project Overview

This is a Spring Boot microservices banking application with 4 independent services:

1. **Auth Service** (Port 8081) - User registration and authentication
2. **Account Service** (Port 8082) - Account management with saga pattern
3. **Customer Service** (Port 8083) - Customer profile management
4. **Transaction Service** (Port 8084) - Transaction recording and history

## Architecture

```
┌─────────────────────────────────────────────────────────────┐
│                    Client / API Gateway                       │
└─────────────────────────────────────────────────────────────┘
         ↓              ↓              ↓             ↓
    ┌─────────┐  ┌──────────┐  ┌──────────┐  ┌──────────────┐
    │  Auth   │  │ Account  │  │ Customer │  │ Transaction  │
    │Service  │  │  Service │  │ Service  │  │ Service      │
    │ :8081   │  │  :8082   │  │  :8083   │  │ :8084        │
    └─────────┘  └──────────┘  └──────────┘  └──────────────┘
         ↓              ↓              ↓             ↓
    ┌─────────┐  ┌──────────┐  ┌──────────┐  ┌──────────────┐
    │  H2 DB  │  │  H2 DB   │  │  H2 DB   │  │  H2 DB       │
    └─────────┘  └──────────┘  └──────────┘  └──────────────┘
```

## Key Features

### 1. Auth Service
- User registration with encrypted passwords (BCrypt)
- User login validation
- User profile retrieval
- User deletion (internal endpoint)

### 2. Account Service
- Account opening with **Saga Pattern** orchestration
- Deposit and withdrawal operations
- Account-to-account transfers
- Balance inquiry
- Transaction history retrieval
- **Feign Client** integration with other services

### 3. Customer Service
- Customer creation and management
- Customer profile updates
- Customer retrieval by ID or account number
- Customer deletion (internal endpoint)

### 4. Transaction Service
- Transaction recording with type and category
- Transaction history retrieval
- Transaction details query
- Transaction deletion (internal endpoint)

## Technology Stack

- **Framework**: Spring Boot 3.5.10
- **Java Version**: 21
- **Database**: H2 (In-Memory)
- **ORM**: Hibernate JPA
- **Service Communication**: Feign Client
- **Cloud**: Spring Cloud 2025.0.1
- **Build Tool**: Maven
- **Security**: Spring Security + BCrypt

## Running the Services

### Prerequisites
- Java 21 installed
- Maven installed

### Build All Services
```bash
cd spring-bank-gc

# Build auth-service
cd auth-service
mvn clean install
cd ..

# Build account-service
cd account-service
mvn clean install
cd ..

# Build customer-service
cd customer-service
mvn clean install
cd ..

# Build transaction-service
cd transaction-service
mvn clean install
cd ..
```

### Run Services (in separate terminals)

**Terminal 1 - Auth Service**:
```bash
cd auth-service
mvn spring-boot:run
```

**Terminal 2 - Customer Service**:
```bash
cd customer-service
mvn spring-boot:run
```

**Terminal 3 - Transaction Service**:
```bash
cd transaction-service
mvn spring-boot:run
```

**Terminal 4 - Account Service**:
```bash
cd account-service
mvn spring-boot:run
```

## Sample Workflow

### 1. Register User
```bash
curl -X POST http://localhost:8081/auth/bank/api/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "john_doe",
    "password": "securePass123",
    "accountNumber": "ACC1234567890"
  }'
```

### 2. Login
```bash
curl -X POST http://localhost:8081/auth/bank/api/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "john_doe",
    "password": "securePass123"
  }'
```

### 3. Open Account
```bash
curl -X POST http://localhost:8082/accounts/bank/api/open \
  -H "Content-Type: application/json" \
  -H "X-User-Id: {userId}" \
  -d '{
    "userId": "550e8400-e29b-41d4-a716-446655440000",
    "accountType": "SAVING",
    "initialBalance": 5000
  }'
```

### 4. Deposit Money
```bash
curl -X POST "http://localhost:8082/accounts/bank/api/deposit/ACC1234567890/1000/BRANCH001"
```

### 5. Check Balance
```bash
curl http://localhost:8082/accounts/bank/api/balance/ACC1234567890
```

### 6. Withdraw Money
```bash
curl -X POST "http://localhost:8082/accounts/bank/api/withdraw/ACC1234567890/500/ATM001"
```

### 7. Transfer Funds
```bash
curl -X POST "http://localhost:8082/accounts/bank/api/transfer/ACC1234567890/ACC9876543210/250"
```

## Exception Handling

All services implement **ProblemDetail** based error responses:

### Error Response Format
```json
{
  "type": "about:blank",
  "title": "Error Title",
  "status": 400,
  "detail": "Error message",
  "timestamp": "2026-02-26T10:30:00Z",
  "path": "/endpoint/path"
}
```

### Common HTTP Status Codes
- **200 OK**: Successful GET/POST/PUT
- **201 Created**: Resource successfully created
- **400 Bad Request**: Invalid input or business logic error
- **401 Unauthorized**: Authentication failure
- **404 Not Found**: Resource not found
- **409 Conflict**: Resource already exists
- **500 Internal Server Error**: Server error

## Database Access

### H2 Console
Each service runs H2 in-memory database. Access via:

**Transaction Service H2 Console**:
```
http://localhost:8084/txn/h2-console
```

**Login credentials**:
- JDBC URL: `jdbc:h2:mem:[service-name]-db`
- User: `sa`
- Password: (leave blank)

## Service Communication (Feign Clients)

Account Service communicates with other services via Feign:

1. **AuthServiceClient** → Auth Service
2. **CustomerServiceClient** → Customer Service
3. **TransactionServiceClient** → Transaction Service

### Configuration (application.yaml)
```yaml
auth-service:
  url: http://localhost:8081

customer-service:
  url: http://localhost:8083

transaction-service:
  url: http://localhost:8084
```

## Saga Pattern - Account Opening

The account opening process uses **Saga Orchestrator** pattern:

1. **Validate User** - Check if user exists and is enabled (Auth Service)
2. **Create Customer** - Create customer record (Customer Service)
3. **Open Account** - Create account in database (Account Service)
4. **Link Account** - Update customer with account number (Customer Service)

If any step fails, appropriate error response is returned with status code 4xx or 5xx.

## API Documentation

- [Auth Service API](./AUTH_SERVICE_API.md)
- [Account Service API](./ACCOUNT_SERVICE_API.md)
- [Customer Service API](./CUSTOMER_SERVICE_API.md)
- [Transaction Service API](./TRANSACTION_SERVICE_API.md)

## Project Structure

```
spring-bank-gc/
├── auth-service/
│   ├── src/main/java/com/bank/subhan/users/
│   │   ├── entity/User.java
│   │   ├── repository/UserRepository.java
│   │   ├── service/UserService.java
│   │   ├── controller/UserController.java
│   │   ├── dto/
│   │   └── exception/
│   ├── src/main/resources/application.yaml
│   └── pom.xml
├── account-service/
│   ├── src/main/java/com/bank/subhan/account/
│   │   ├── entity/Account.java
│   │   ├── repository/AccountRepository.java
│   │   ├── service/AccountService.java
│   │   ├── orchestrator/AccountOrchestrator.java
│   │   ├── controller/AccountController.java
│   │   ├── client/ (Feign Clients)
│   │   ├── dto/
│   │   ├── enums/
│   │   └── exception/
│   ├── src/main/resources/application.yaml
│   └── pom.xml
├── customer-service/
│   ├── src/main/java/com/bank/subhan/customer/
│   │   ├── entity/Customer.java
│   │   ├── repository/CustomerRepository.java
│   │   ├── service/CustomerService.java
│   │   ├── controller/CustomerController.java
│   │   ├── dto/
│   │   └── exception/
│   ├── src/main/resources/application.yaml
│   └── pom.xml
└── transaction-service/
    ├── src/main/java/com/bank/subhan/transaction/
    │   ├── entity/Transaction.java
    │   ├── repository/TransactionRepository.java
    │   ├── service/TransactionService.java
    │   ├── controller/TransactionController.java
    │   ├── dto/
    │   ├── enums/
    │   └── exception/
    ├── src/main/resources/application.yaml
    └── pom.xml
```

## Troubleshooting

### Port Already in Use
Change the port in `application.yaml` for the conflicting service.

### Connection Refused
Ensure all services are running on their respective ports.

### NPE in Feign Clients
Check if downstream service URL is correct in `application.yaml`.

### Database Lock Issues
H2 in-memory databases sometimes lock. Restart the service.

## Future Enhancements

1. Implement Circuit Breaker pattern with Hystrix
2. Add distributed transaction logging
3. Implement message queue (RabbitMQ/Kafka) for async operations
4. Add API Gateway (Spring Cloud Gateway)
5. Add Service Discovery (Eureka)
6. Add Distributed Tracing (Sleuth + Zipkin)
7. Add caching layer (Redis)
8. Implement JWT token-based authentication
9. Add rate limiting
10. Add Swagger UI for API documentation

## Support

For issues or questions, please refer to the individual service API documentation files.
