# Transaction Service - API Documentation

## Service Configuration
- **Port**: 8084
- **Context Path**: /txn
- **Database**: H2 In-Memory Database
- **URL**: http://localhost:8084/txn
- **H2 Console**: http://localhost:8084/h2-console

## Endpoints

### 1. Create Transaction (Internal)
**Endpoint**: `POST /txn/bank/internal/txn-create`

**Request Body**:
```json
{
  "accountNumber": "ACC1234567890",
  "txnType": "CREDIT",
  "txnCategory": "DEPOSIT",
  "amount": 1000,
  "referenceId": "BRANCH001"
}
```

**Response** (201 Created):
```json
{
  "transactionId": "txn-550e8400-e29b-41d4-a716-446655440000",
  "accountNumber": "ACC1234567890",
  "txnType": "CREDIT",
  "txnCategory": "DEPOSIT",
  "amount": 1000,
  "referenceId": "BRANCH001",
  "message": "Transaction created successfully"
}
```

---

### 2. Get Transaction by ID
**Endpoint**: `GET /txn/bank/api/transaction/{transactionId}`

**Example**: `GET /txn/bank/api/transaction/txn-550e8400-e29b-41d4-a716-446655440000`

**Response** (200 OK):
```json
{
  "transactionId": "txn-550e8400-e29b-41d4-a716-446655440000",
  "accountNumber": "ACC1234567890",
  "txnType": "CREDIT",
  "txnCategory": "DEPOSIT",
  "amount": 1000,
  "referenceId": "BRANCH001"
}
```

---

### 3. Get Transaction History for Account
**Endpoint**: `GET /txn/bank/api/history/{accountNumber}`

**Example**: `GET /txn/bank/api/history/ACC1234567890`

**Response** (200 OK):
```json
[
  {
    "transactionId": "txn-550e8400-e29b-41d4-a716-446655440000",
    "accountNumber": "ACC1234567890",
    "txnType": "CREDIT",
    "txnCategory": "DEPOSIT",
    "amount": 1000,
    "referenceId": "BRANCH001"
  },
  {
    "transactionId": "txn-550e8400-e29b-41d4-a716-446655440001",
    "accountNumber": "ACC1234567890",
    "txnType": "DEBIT",
    "txnCategory": "WITHDRAWAL",
    "amount": 500,
    "referenceId": "ATM001"
  }
]
```

---

### 4. Delete Transaction (Internal)
**Endpoint**: `POST /txn/internal/delete/{transactionId}`

**Example**: `POST /txn/internal/delete/txn-550e8400-e29b-41d4-a716-446655440000`

**Response** (200 OK):
```json
"Transaction deleted successfully"
```

---

## Error Handling

### Transaction Not Found (404 Not Found)
```json
{
  "type": "about:blank",
  "title": "Not Found",
  "status": 404,
  "detail": "Transaction not found",
  "timestamp": "2026-02-26T10:30:00Z",
  "path": "/txn/bank/api/transaction/invalid-id"
}
```

---

## Database Schema

### Transactions Table
```sql
CREATE TABLE transactions (
    transaction_id VARCHAR(36) PRIMARY KEY,
    account_number VARCHAR(20) NOT NULL,
    txn_type VARCHAR(20) NOT NULL,
    txn_category VARCHAR(20) NOT NULL,
    amount DECIMAL(19,2) NOT NULL,
    reference_id VARCHAR(50),
    created_at TIMESTAMP NOT NULL
);
```

---

## Enums

**TxnType**:
- CREDIT
- DEBIT

**TxnCategory**:
- DEPOSIT
- WITHDRAWAL
- TRANSFER_IN
- TRANSFER_OUT

---

## Transaction Flow Examples

### Example 1: Deposit Transaction
```json
{
  "accountNumber": "ACC1234567890",
  "txnType": "CREDIT",
  "txnCategory": "DEPOSIT",
  "amount": 1000,
  "referenceId": "BRANCH_NYC_001"
}
```

### Example 2: Withdrawal Transaction
```json
{
  "accountNumber": "ACC1234567890",
  "txnType": "DEBIT",
  "txnCategory": "WITHDRAWAL",
  "amount": 500,
  "referenceId": "ATM_CENTRAL_002"
}
```

### Example 3: Transfer Out Transaction
```json
{
  "accountNumber": "ACC1234567890",
  "txnType": "DEBIT",
  "txnCategory": "TRANSFER_OUT",
  "amount": 250,
  "referenceId": "ACC9876543210"
}
```

### Example 4: Transfer In Transaction
```json
{
  "accountNumber": "ACC9876543210",
  "txnType": "CREDIT",
  "txnCategory": "TRANSFER_IN",
  "amount": 250,
  "referenceId": "ACC1234567890"
}
```
