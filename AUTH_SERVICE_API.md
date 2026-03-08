# Auth Service - API Documentation

## Service Configuration
- **Port**: 8081
- **Context Path**: /auth
- **Database**: H2 In-Memory Database
- **URL**: http://localhost:8081/auth

## Endpoints

### 1. Register User
**Endpoint**: `POST /auth/bank/api/register`

**Request Body**:
```json
{
  "username": "john_doe",
  "password": "secure_password",
  "accountNumber": "ACC1234567890"
}
```

**Response** (201 Created):
```json
{
  "userId": "550e8400-e29b-41d4-a716-446655440000",
  "username": "john_doe",
  "accountNumber": "ACC1234567890",
  "role": "USER",
  "enabled": true,
  "message": "User registered successfully"
}
```

---

### 2. Login User
**Endpoint**: `POST /auth/bank/api/login`

**Request Body**:
```json
{
  "username": "john_doe",
  "password": "secure_password"
}
```

**Response** (200 OK):
```json
{
  "userId": "550e8400-e29b-41d4-a716-446655440000",
  "username": "john_doe",
  "accountNumber": "ACC1234567890",
  "role": "USER",
  "enabled": true,
  "message": "Login successful"
}
```

---

### 3. Get User by ID
**Endpoint**: `GET /auth/bank/api/user/{userId}`

**Response** (200 OK):
```json
{
  "userId": "550e8400-e29b-41d4-a716-446655440000",
  "username": "john_doe",
  "accountNumber": "ACC1234567890",
  "role": "USER",
  "enabled": true
}
```

---

### 4. Delete User (Internal)
**Endpoint**: `POST /auth/bank/internal/delete/{userId}`

**Response** (200 OK):
```json
"User deleted successfully"
```

---

## Error Handling

The service uses ProblemDetail for error responses:

**404 Not Found**:
```json
{
  "type": "about:blank",
  "title": "Not Found",
  "status": 404,
  "detail": "User not found",
  "timestamp": "2026-02-26T10:30:00Z",
  "path": "/auth/bank/api/user/invalid-id"
}
```

**409 Conflict** (User Already Exists):
```json
{
  "type": "about:blank",
  "title": "Conflict",
  "status": 409,
  "detail": "Username already exists",
  "timestamp": "2026-02-26T10:30:00Z",
  "path": "/auth/bank/api/register"
}
```

**401 Unauthorized** (Invalid Credentials):
```json
{
  "type": "about:blank",
  "title": "Unauthorized",
  "status": 401,
  "detail": "Invalid credentials",
  "timestamp": "2026-02-26T10:30:00Z",
  "path": "/auth/bank/api/login"
}
```

---

## Database Schema

### Users Table
```sql
CREATE TABLE users (
    user_id VARCHAR(36) PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL,
    account_number VARCHAR(20) UNIQUE NOT NULL,
    enabled BOOLEAN DEFAULT true,
    created_at TIMESTAMP NOT NULL
);
```
