# API Specification

## Spring Boot Auth Service API Documentation

This document provides comprehensive API specifications for the Spring Boot Auth Service, including endpoints, request/response formats, authentication, and usage examples.

## Table of Contents

1. [Overview](#overview)
2. [Base URL](#base-url)
3. [Authentication](#authentication)
4. [API Endpoints](#api-endpoints)
5. [Data Models](#data-models)
6. [Error Handling](#error-handling)
7. [Examples](#examples)
8. [Swagger Documentation](#swagger-documentation)

## Overview

The Auth Service provides a RESTful API for user authentication, authorization, and management. All API endpoints return JSON responses and use standard HTTP status codes.

**Features:**
- JWT-based authentication
- User management (CRUD operations)
- Account state management
- Password policies
- Role-based access control

## Base URL

```
Development: http://localhost:8080
Production: https://your-domain.com
```

## Authentication

### JWT Token Format

The service uses JWT (JSON Web Tokens) for authentication. Include the token in the `Authorization` header:

```
Authorization: Bearer <jwt_token>
```

### Token Structure

JWT tokens contain the following claims:
- `sub`: Subject (username)
- `iat`: Issued at timestamp
- `exp`: Expiration timestamp
- `userType`: User role (ADMIN/USER)
- `userId`: User ID

## API Endpoints

### 1. Health Check

#### GET /api/health

Check service health status.

**Response:**
```json
{
  "success": true,
  "message": "Service is healthy",
  "data": {
    "status": "UP",
    "timestamp": "2024-01-15T10:30:00Z"
  }
}
```

**Status Codes:**
- `200 OK`: Service is healthy
- `503 Service Unavailable`: Service is down

---

### 2. User Authentication

#### POST /api/login

Authenticate user and receive JWT token.

**Request Body:**
```json
{
  "username": "user@example.com",
  "password": "SecurePassword123!"
}
```

**Response (Success):**
```json
{
  "success": true,
  "message": "Authentication successful",
  "data": "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJ1c2VyQGV4YW1wbGUuY29tIiwiaWF0IjoxNTE2MjM5MDIyfQ.SflKxwRJSMeKKF2QT4fwpMeJf36POk6yJV_adQssw5c"
}
```

**Response (Failure):**
```json
{
  "success": false,
  "message": "Invalid credentials"
}
```

**Status Codes:**
- `200 OK`: Authentication successful
- `400 Bad Request`: Invalid input
- `401 Unauthorized`: Invalid credentials
- `423 Locked`: Account is locked

---

### 3. Token Verification

#### POST /api/verify

Verify JWT token validity.

**Request Body:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9..."
}
```

**Response (Valid Token):**
```json
{
  "success": true,
  "message": "Token is valid",
  "data": {
    "username": "user@example.com",
    "userType": "ADMIN",
    "userId": 1
  }
}
```

**Response (Invalid Token):**
```json
{
  "success": false,
  "message": "Token is invalid or expired"
}
```

**Status Codes:**
- `200 OK`: Token verification completed
- `400 Bad Request`: Invalid input
- `401 Unauthorized`: Invalid token

---

### 4. User Registration

#### POST /api/register

Register a new user (Admin only).

**Headers:**
```
Authorization: Bearer <admin_jwt_token>
```

**Request Body:**
```json
{
  "username": "newuser@example.com",
  "password": "SecurePassword123!",
  "userType": "USER"
}
```

**Response (Success):**
```json
{
  "success": true,
  "message": "User registered successfully",
  "data": {
    "id": 2,
    "username": "newuser@example.com",
    "userType": "USER",
    "state": "INACTIVE"
  }
}
```

**Response (Failure):**
```json
{
  "success": false,
  "message": "User already exists"
}
```

**Status Codes:**
- `200 OK`: User registered successfully
- `400 Bad Request`: Invalid input
- `401 Unauthorized`: Invalid or missing token
- `403 Forbidden`: Insufficient privileges
- `409 Conflict`: User already exists

---

### 5. Account Activation

#### POST /api/activate

Activate an inactive user account (Admin only).

**Headers:**
```
Authorization: Bearer <admin_jwt_token>
```

**Request Body:**
```json
{
  "username": "newuser@example.com"
}
```

**Response (Success):**
```json
{
  "success": true,
  "message": "Account activated successfully"
}
```

**Response (Failure):**
```json
{
  "success": false,
  "message": "Account already active"
}
```

**Status Codes:**
- `200 OK`: Account activated successfully
- `400 Bad Request`: Invalid input
- `401 Unauthorized`: Invalid or missing token
- `403 Forbidden`: Insufficient privileges
- `404 Not Found`: User not found

---

### 6. Account Unlocking

#### POST /api/unlock

Unlock a locked user account (Admin only).

**Headers:**
```
Authorization: Bearer <admin_jwt_token>
```

**Request Body:**
```json
{
  "username": "lockeduser@example.com"
}
```

**Response (Success):**
```json
{
  "success": true,
  "message": "Account unlocked successfully"
}
```

**Response (Failure):**
```json
{
  "success": false,
  "message": "Account not locked"
}
```

**Status Codes:**
- `200 OK`: Account unlocked successfully
- `400 Bad Request`: Invalid input
- `401 Unauthorized`: Invalid or missing token
- `403 Forbidden`: Insufficient privileges
- `404 Not Found`: User not found

---

### 7. Password Change

#### POST /api/change-password

Change user password (Authenticated users).

**Headers:**
```
Authorization: Bearer <jwt_token>
```

**Request Body:**
```json
{
  "currentPassword": "OldPassword123!",
  "newPassword": "NewSecurePassword456!"
}
```

**Response (Success):**
```json
{
  "success": true,
  "message": "Password changed successfully"
}
```

**Response (Failure):**
```json
{
  "success": false,
  "message": "Current password is incorrect"
}
```

**Status Codes:**
- `200 OK`: Password changed successfully
- `400 Bad Request`: Invalid input
- `401 Unauthorized`: Invalid or missing token
- `422 Unprocessable Entity`: Password validation failed

---

## Data Models

### User Object

```json
{
  "id": 1,
  "username": "user@example.com",
  "userType": "ADMIN",
  "state": "ACTIVE",
  "loginAttempts": 0,
  "createdAt": "2024-01-15T10:30:00Z",
  "lastLoginAttempt": null
}
```

### User Types

- `ADMIN`: Full access to all features
- `USER`: Limited access to basic features

### User States

- `ACTIVE`: Account is active and can be used
- `INACTIVE`: Account is created but not yet activated
- `LOCKED`: Account is locked due to security violations
- `HOLD`: Account is temporarily suspended

### API Response Format

All API responses follow this standard format:

```json
{
  "success": boolean,
  "message": "string",
  "data": object | string | null
}
```

## Error Handling

### Standard Error Responses

**400 Bad Request:**
```json
{
  "success": false,
  "message": "Validation failed",
  "data": {
    "field": "username",
    "error": "Username is required"
  }
}
```

**401 Unauthorized:**
```json
{
  "success": false,
  "message": "Authentication required"
}
```

**403 Forbidden:**
```json
{
  "success": false,
  "message": "Insufficient privileges"
}
```

**404 Not Found:**
```json
{
  "success": false,
  "message": "Resource not found"
}
```

**500 Internal Server Error:**
```json
{
  "success": false,
  "message": "Internal server error"
}
```

## Examples

### Complete Authentication Flow

```bash
# 1. Login to get JWT token
curl -X POST http://localhost:8080/api/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin@auth.local",
    "password": "AdminSecurePass123!"
  }'

# Response: {"success": true, "data": "eyJhbGciOiJIUzI1NiJ9..."}

# 2. Use token for protected endpoints
curl -X POST http://localhost:8080/api/register \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiJ9..." \
  -d '{
    "username": "newuser@example.com",
    "password": "SecurePassword123!",
    "userType": "USER"
  }'

# 3. Verify token
curl -X POST http://localhost:8080/api/verify \
  -H "Content-Type: application/json" \
  -d '{
    "token": "eyJhbGciOiJIUzI1NiJ9..."
  }'
```

### Python Example

```python
import requests
import json

class AuthServiceClient:
    def __init__(self, base_url):
        self.base_url = base_url
        self.token = None
    
    def login(self, username, password):
        response = requests.post(
            f"{self.base_url}/api/login",
            json={"username": username, "password": password}
        )
        
        if response.status_code == 200:
            data = response.json()
            if data.get('success'):
                self.token = data.get('data')
                return True
        return False
    
    def register_user(self, username, password, user_type):
        if not self.token:
            raise Exception("Not authenticated")
        
        headers = {"Authorization": f"Bearer {self.token}"}
        response = requests.post(
            f"{self.base_url}/api/register",
            headers=headers,
            json={
                "username": username,
                "password": password,
                "userType": user_type
            }
        )
        
        return response.json()
    
    def change_password(self, current_password, new_password):
        if not self.token:
            raise Exception("Not authenticated")
        
        headers = {"Authorization": f"Bearer {self.token}"}
        response = requests.post(
            f"{self.base_url}/api/change-password",
            headers=headers,
            json={
                "currentPassword": current_password,
                "newPassword": new_password
            }
        )
        
        return response.json()

# Usage
client = AuthServiceClient("http://localhost:8080")
if client.login("admin@auth.local", "AdminSecurePass123!"):
    result = client.register_user("user@example.com", "Password123!", "USER")
    print(result)
```

### JavaScript/Node.js Example

```javascript
class AuthServiceClient {
    constructor(baseUrl) {
        this.baseUrl = baseUrl;
        this.token = null;
    }
    
    async login(username, password) {
        try {
            const response = await fetch(`${this.baseUrl}/api/login`, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ username, password })
            });
            
            const data = await response.json();
            if (data.success) {
                this.token = data.data;
                return true;
            }
            return false;
        } catch (error) {
            console.error('Login failed:', error);
            return false;
        }
    }
    
    async registerUser(username, password, userType) {
        if (!this.token) {
            throw new Error('Not authenticated');
        }
        
        const response = await fetch(`${this.baseUrl}/api/register`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                'Authorization': `Bearer ${this.token}`
            },
            body: JSON.stringify({ username, password, userType })
        });
        
        return response.json();
    }
    
    async changePassword(currentPassword, newPassword) {
        if (!this.token) {
            throw new Error('Not authenticated');
        }
        
        const response = await fetch(`${this.baseUrl}/api/change-password`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                'Authorization': `Bearer ${this.token}`
            },
            body: JSON.stringify({ currentPassword, newPassword })
        });
        
        return response.json();
    }
}

// Usage
const client = new AuthServiceClient('http://localhost:8080');
client.login('admin@auth.local', 'AdminSecurePass123!')
    .then(success => {
        if (success) {
            return client.registerUser('user@example.com', 'Password123!', 'USER');
        }
    })
    .then(result => console.log(result))
    .catch(error => console.error(error));
```

## Swagger Documentation

### Access Swagger UI

The API documentation is available through Swagger UI at:

```
http://localhost:8080/swagger-ui/index.html
```

### Features

- **Interactive Documentation**: Test API endpoints directly from the browser
- **Request/Response Examples**: See example requests and responses
- **Authentication**: Test with JWT tokens
- **Schema Validation**: Validate request/response schemas
- **Export**: Download OpenAPI specification

### OpenAPI Specification

The OpenAPI 3.0 specification is available at:

```
http://localhost:8080/v3/api-docs
```

### Using Swagger UI

1. **Navigate to**: http://localhost:8080/swagger-ui/index.html
2. **Authenticate**: Click "Authorize" and enter your JWT token
3. **Explore Endpoints**: Browse available API endpoints
4. **Test APIs**: Execute requests directly from the UI
5. **View Schemas**: Examine request/response data models

## Rate Limiting

Currently, the service does not implement rate limiting. Consider implementing rate limiting for production use, especially for authentication endpoints.

## Security Considerations

1. **HTTPS**: Always use HTTPS in production
2. **Token Storage**: Store JWT tokens securely
3. **Token Expiration**: Monitor token expiration times
4. **Password Policies**: Enforce strong password requirements
5. **Account Locking**: Implement progressive account locking
6. **Audit Logging**: Log all authentication attempts

## Support

For API support and questions:
- Check the Swagger documentation
- Review the IAM Implementation Guide
- Examine the Flask client example
- Check application logs for debugging information
