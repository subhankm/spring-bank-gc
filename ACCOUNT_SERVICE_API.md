# Account Service - API Documentation

## Service Configuration
- **Port**: 8082
- **Context Path**: /accounts
- **Database**: H2 In-Memory Database
- **URL**: http://localhost:8082/accounts
- **Feign Clients**: Auth Service, Customer Service, Transaction Service

## Endpoints

### 1. Open New Account (Saga Pattern with Compensation)
**Endpoint**: `POST /accounts/bank/api/open`

**Request Body**:
```json
{
  "username": "john_doe",
  "password": "Pass@123",
  "roles": "USER",
  "name": "John Doe",
  "email": "john@example.com",
  "phoneNumber": "+1234567890",
  "accountType": "SAVING"
}
```

**Response** (201 Created):
```json
{
  "accountNumber": "ACC1234567890",
  "userId": "550e8400-e29b-41d4-a716-446655440000",
  "accountType": "SAVING",
  "balance": 0,
  "active": true,
  "message": "Account opened successfully with user registration and customer profile"
}
```

**Process Flow** (Saga with Compensation):
1. **Register User** - Creates user in Auth Service with username/password
   - If failure: Rollback not needed (no user created)
   
2. **Generate Account Number** - Creates unique 13-digit account number (ACC prefix + 10 digits)
   
3. **Create Customer** - Creates customer record with name, email, phone, account number
   - If failure: Deletes registered user (compensation)
   
4. **Open Account** - Creates account with ZERO balance and generated account number
   - If failure: Deletes customer and user (compensation)

**Compensation Handling**:
- Account opening failures trigger rollback cascade
- All partial transactions are cleaned up
- User receives clear error message with status code

---

### 2. Deposit Amount
**Endpoint**: `POST /accounts/bank/api/deposit/{accountNumber}/{amount}/{branchId}`

**Example**: `POST /accounts/bank/api/deposit/ACC1234567890/1000/BRANCH001`

**Response** (200 OK):
```json
{
  "transactionId": "txn-123456",
  "accountNumber": "ACC1234567890",
  "amount": 1000,
  "message": "Deposit successful"
}
```

---

### 3. Withdraw Amount
**Endpoint**: `POST /accounts/bank/api/withdraw/{accountNumber}/{amount}/{atmId}`

**Example**: `POST /accounts/bank/api/withdraw/ACC1234567890/500/ATM001`

**Response** (200 OK):
```json
{
  "transactionId": "txn-123457",
  "accountNumber": "ACC1234567890",
  "amount": 500,
  "message": "Withdrawal successful"
}
```

---

### 4. Transfer Funds
**Endpoint**: `POST /accounts/bank/api/transfer/{fromAccount}/{toAccount}/{amount}`

**Example**: `POST /accounts/bank/api/transfer/ACC1234567890/ACC9876543210/250`

**Response** (200 OK):
```json
{
  "transactionId": "txn-123458",
  "accountNumber": "ACC1234567890",
  "amount": 250,
  "message": "Transfer successful"
}
```

---

### 5. Get Transaction History
**Endpoint**: `GET /accounts/bank/api/transactions/{accountNumber}`

**Example**: `GET /accounts/bank/api/transactions/ACC1234567890`

**Response** (200 OK):
```json
[
  {
    "transactionId": "txn-123456",
    "accountNumber": "ACC1234567890",
    "txnType": "CREDIT",
    "txnCategory": "DEPOSIT",
    "amount": "1000",
    "referenceId": "BRANCH001"
  }
]
```

---

### 6. Get Account Balance
**Endpoint**: `GET /accounts/bank/api/balance/{accountNumber}`

**Example**: `GET /accounts/bank/api/balance/ACC1234567890`

**Response** (200 OK):
```json
{
  "accountNumber": "ACC1234567890",
  "balance": 5500
}
```

---

## Error Handling

### Insufficient Funds (400 Bad Request)
```json
{
  "type": "about:blank",
  "title": "Bad Request",
  "status": 400,
  "detail": "Insufficient funds in account",
  "timestamp": "2026-02-26T10:30:00Z",
  "path": "/accounts/bank/api/withdraw/ACC1234567890/10000/ATM001"
}
```

### Account Not Found (404 Not Found)
```json
{
  "type": "about:blank",
  "title": "Not Found",
  "status": 404,
  "detail": "Account not found",
  "timestamp": "2026-02-26T10:30:00Z",
  "path": "/accounts/bank/api/balance/INVALID"
}
```

### Downstream Service Error (500 Internal Server Error)
```json
{
  "type": "about:blank",
  "title": "Internal Server Error",
  "status": 500,
  "detail": "Saga failed: User is not enabled",
  "timestamp": "2026-02-26T10:30:00Z",
  "path": "/accounts/bank/api/open",
  "statusCode": 500
}
```

---

## Database Schema

### Accounts Table
```sql
CREATE TABLE accounts (
    account_number VARCHAR(20) PRIMARY KEY,
    account_type VARCHAR(20) NOT NULL,
    balance DECIMAL(19,2) NOT NULL,
    user_id VARCHAR(36) NOT NULL,
    active BOOLEAN DEFAULT true,
    created_at TIMESTAMP NOT NULL
);
```

## Enums

**AccountType**: SAVING, CURRENT, INVESTMENT, CREDIT
**TxnType**: CREDIT, DEBIT
**TxnCategory**: DEPOSIT, WITHDRAWAL, TRANSFER_IN, TRANSFER_OUT

---

## Inter-Service Communication

This service uses **Feign Clients** to communicate with other services:

1. **AuthServiceClient** - Validates user credentials
2. **CustomerServiceClient** - Creates and updates customer records
3. **TransactionServiceClient** - Records transactions
