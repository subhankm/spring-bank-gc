# Customer Service - API Documentation

## Service Configuration
- **Port**: 8083
- **Context Path**: /customers
- **Database**: H2 In-Memory Database
- **URL**: http://localhost:8083/customers

## Endpoints

### 1. Create Customer (Internal)
**Endpoint**: `POST /customers/bank/internal/create-customer`

**Request Body**:
```json
{
  "name": "John Doe",
  "email": "john@example.com",
  "phoneNumber": "+1234567890",
  "accountNumber": "ACC1234567890"
}
```

**Response** (201 Created):
```json
{
  "customerId": "cust-123456",
  "name": "John Doe",
  "email": "john@example.com",
  "phoneNumber": "+1234567890",
  "accountNumber": "ACC1234567890",
  "message": "Customer created successfully"
}
```

---

### 2. Get Customer by ID
**Endpoint**: `GET /customers/bank/api/customer/{customerId}`

**Example**: `GET /customers/bank/api/customer/cust-123456`

**Response** (200 OK):
```json
{
  "customerId": "cust-123456",
  "name": "John Doe",
  "email": "john@example.com",
  "phoneNumber": "+1234567890",
  "accountNumber": "ACC1234567890",
  "message": null
}
```

---

### 3. Get Customer by Account Number
**Endpoint**: `GET /customers/bank/api/account/{accountNumber}`

**Example**: `GET /customers/bank/api/account/ACC1234567890`

**Response** (200 OK):
```json
{
  "customerId": "cust-123456",
  "name": "John Doe",
  "email": "john@example.com",
  "phoneNumber": "+1234567890",
  "accountNumber": "ACC1234567890"
}
```

---

### 4. Update Customer
**Endpoint**: `PUT /customers/bank/api/customer/{customerId}`

**Example**: `PUT /customers/bank/api/customer/cust-123456`

**Request Body**:
```json
{
  "name": "John Doe Updated",
  "email": "john@example.com",
  "phoneNumber": "+9876543210",
  "accountNumber": "ACC1234567890"
}
```

**Response** (200 OK):
```json
{
  "customerId": "cust-123456",
  "name": "John Doe Updated",
  "email": "john@example.com",
  "phoneNumber": "+9876543210",
  "accountNumber": "ACC1234567890",
  "message": "Customer updated successfully"
}
```

---

### 5. Delete Customer (Internal)
**Endpoint**: `POST /customers/internal/delete/{customerId}`

**Example**: `POST /customers/internal/delete/cust-123456`

**Response** (200 OK):
```json
"Customer deleted successfully"
```

---

## Error Handling

### Customer Not Found (404 Not Found)
```json
{
  "type": "about:blank",
  "title": "Not Found",
  "status": 404,
  "detail": "Customer not found",
  "timestamp": "2026-02-26T10:30:00Z",
  "path": "/customers/bank/api/customer/invalid-id"
}
```

### Customer Already Exists (409 Conflict)
```json
{
  "type": "about:blank",
  "title": "Conflict",
  "status": 409,
  "detail": "Customer with this email already exists",
  "timestamp": "2026-02-26T10:30:00Z",
  "path": "/customers/bank/internal/create-customer"
}
```

---

## Database Schema

### Customers Table
```sql
CREATE TABLE customers (
    customer_id VARCHAR(36) PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    phone_number VARCHAR(20) NOT NULL,
    account_number VARCHAR(20),
    created_at TIMESTAMP NOT NULL
);
```
