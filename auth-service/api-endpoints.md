# Authentication Service API Endpoints Documentation

This document outlines the API endpoints implemented in the Authentication Service, including request and response formats with realistic examples.

## Base URL
All API paths are prefixed with:
`http://localhost:8081`

---

## Global Response Format

Every API endpoint returns a standardized JSON structure:

```json
{
  "success": true,
  "message": "Status description message",
  "data": { ... },
  "timestamp": "2026-07-11T22:45:00"
}
```

---

## Endpoints

### 1. User Signup
Registers a new user in the system with `LOCAL` provider and `emailVerified = false`.

* **URL:** `/api/auth/v1/signup`
* **Method:** `POST`
* **Headers:** `Content-Type: application/json`
* **Validation Rules:**
  * `name`: Required, minimum 2 characters.
  * `email`: Required, must be a valid email format.
  * `password`: Required, minimum 8 characters.

#### Request Body
```json
{
  "name": "Jane Doe",
  "email": "jane.doe@example.com",
  "password": "SecurePassword123"
}
```

#### Success Response (201 Created)
```json
{
  "success": true,
  "message": "User registered successfully",
  "data": {
    "userId": "c56a4180-65aa-42ec-a945-5fd21dec0538",
    "name": "Jane Doe",
    "email": "jane.doe@example.com",
    "provider": "LOCAL",
    "emailVerified": false,
    "createdAt": "2026-07-11T22:30:15"
  },
  "timestamp": "2026-07-11T22:30:15.123456"
}
```

#### Error Response: Validation Failed (400 Bad Request)
```json
{
  "success": false,
  "message": "Validation failed",
  "data": {
    "password": "Password must be at least 8 characters long",
    "email": "Please provide a valid email address"
  },
  "timestamp": "2026-07-11T22:31:00.654321"
}
```

#### Error Response: Email Already Exists (409 Conflict)
```json
{
  "success": false,
  "message": "An account with this email already exists",
  "timestamp": "2026-07-11T22:32:00.111222"
}
```

---

### 2. User Login
Authenticates a user and generates a JWT access token valid for 24 hours (configurable).

* **URL:** `/api/auth/v1/login`
* **Method:** `POST`
* **Headers:** `Content-Type: application/json`

#### Request Body
```json
{
  "email": "jane.doe@example.com",
  "password": "SecurePassword123"
}
```

#### Success Response (200 OK)
```json
{
  "success": true,
  "message": "Login successful",
  "data": {
    "accessToken": "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJjNTZhNDE4MC02NWFhLTQyZWMtYTk0NS01ZmQyMWRlYzA1MzgiLCJ1c2VySWQiOiJjNTZhNDE4MC02NWFhLTQyZWMtYTk0NS01ZmQyMWRlYzA1MzgiLCJlbWFpbCI6ImphbmUuZG9lQGV4YW1wbGUuY29tIiwiaWF0IjoxNzg5MTcyMzAwLCJleHAiOjE3ODkyNTg3MDB9.someSignatureHere...",
    "tokenType": "Bearer",
    "user": {
      "userId": "c56a4180-65aa-42ec-a945-5fd21dec0538",
      "name": "Jane Doe",
      "email": "jane.doe@example.com",
      "provider": "LOCAL",
      "emailVerified": false,
      "createdAt": "2026-07-11T22:30:15"
    }
  },
  "timestamp": "2026-07-11T22:35:00.987654"
}
```

#### Error Response: Invalid Credentials (401 Unauthorized)
```json
{
  "success": false,
  "message": "Invalid email or password",
  "timestamp": "2026-07-11T22:36:00.123456"
}
```

---

### 3. Get Current User Profile
Retrieves the user profile details extracted from the provided Bearer JWT.

* **URL:** `/api/auth/v1/me`
* **Method:** `GET`
* **Headers:** 
  * `Authorization: Bearer <your_access_token>`

#### Success Response (200 OK)
```json
{
  "success": true,
  "message": "User details retrieved successfully",
  "data": {
    "userId": "c56a4180-65aa-42ec-a945-5fd21dec0538",
    "name": "Jane Doe",
    "email": "jane.doe@example.com",
    "provider": "LOCAL",
    "emailVerified": false,
    "createdAt": "2026-07-11T22:30:15"
  },
  "timestamp": "2026-07-11T22:40:00.123"
}
```

#### Error Response: Expired or Invalid Token (401 Unauthorized)
```json
{
  "success": false,
  "message": "JWT token has expired",
  "timestamp": "2026-07-11T22:41:00.456"
}
```

---

### 4. Validate Token
Verifies whether a JWT is currently valid. Designed to be consumed by Kong API Gateway or other microservices.

* **URL:** `/api/auth/v1/validate`
* **Method:** `POST`
* **Headers:**
  * `Authorization: Bearer <token_to_validate>`

#### Success Response (200 OK)
```json
{
  "success": true,
  "message": "Token is valid",
  "data": {
    "valid": true
  },
  "timestamp": "2026-07-11T22:42:00.789"
}
```

#### Error Response: Invalid/Expired Token (401 Unauthorized)
```json
{
  "success": false,
  "message": "Invalid JWT token",
  "timestamp": "2026-07-11T22:43:00.012"
}
```
