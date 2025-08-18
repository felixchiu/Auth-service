# IAM Implementation Guide

## Using Spring Boot Auth Service as an IAM Solution

This guide provides comprehensive instructions for implementing the Spring Boot Auth Service as an Identity and Access Management (IAM) solution in your applications and infrastructure.

## Table of Contents

1. [Overview](#overview)
2. [Architecture](#architecture)
3. [Core Features](#core-features)
4. [Integration Patterns](#integration-patterns)
5. [Security Considerations](#security-considerations)
6. [Implementation Examples](#implementation-examples)
7. [Best Practices](#best-practices)
8. [Troubleshooting](#troubleshooting)

## Overview

The Spring Boot Auth Service provides a robust, enterprise-ready IAM solution with the following capabilities:

- **User Management**: Complete user lifecycle management
- **Authentication**: JWT-based authentication with configurable security policies
- **Authorization**: Role-based access control (RBAC)
- **Security**: Password policies, account locking, and audit trails
- **API-First**: RESTful API for easy integration
- **Web Interface**: Admin dashboard for user management

## Architecture

```
┌─────────────────┐    ┌──────────────────┐    ┌─────────────────┐
│   Client Apps   │    │  Auth Service    │    │   Database      │
│                 │    │                  │    │                 │
│ • Web Apps      │◄──►│ • Authentication │◄──►│ • MySQL        │
│ • Mobile Apps   │    │ • Authorization  │    │ • User Data     │
│ • Microservices │    │ • User Mgmt      │    │ • Audit Logs    │
│ • APIs          │    │ • JWT Tokens     │    │                 │
└─────────────────┘    └──────────────────┘    └─────────────────┘
```

### Components

1. **Authentication Layer**: Handles user login, JWT generation, and validation
2. **Authorization Layer**: Manages user roles, permissions, and access control
3. **User Management**: CRUD operations for users, account states, and policies
4. **Security Layer**: Password policies, account locking, and audit logging

## Core Features

### 1. User Management

- **User States**: ACTIVE, INACTIVE, LOCKED, HOLD
- **User Types**: ADMIN, USER
- **Account Lifecycle**: Registration → Activation → Active → (Optional) Locked/Hold

### 2. Authentication

- **JWT Tokens**: Secure, stateless authentication
- **Password Policies**: Configurable strength requirements
- **Account Locking**: Automatic locking after failed attempts
- **Session Management**: Configurable session policies

### 3. Authorization

- **Role-Based Access Control**: ADMIN vs USER privileges
- **Resource Protection**: URL-based access control
- **API Security**: JWT token validation for protected endpoints

### 4. Security Features

- **Password Hashing**: BCrypt with configurable strength
- **Account Locking**: Brute force protection
- **Audit Logging**: Login attempts and user actions
- **CSRF Protection**: Built-in CSRF protection (configurable)

## Integration Patterns

### 1. API Integration

#### Authentication Flow

```mermaid
sequenceDiagram
    participant Client
    participant AuthService
    participant Database
    
    Client->>AuthService: POST /api/login
    AuthService->>Database: Validate credentials
    Database-->>AuthService: User data
    AuthService-->>Client: JWT token
    Client->>Client: Store token
    Client->>ProtectedAPI: Request with Authorization header
```

#### JWT Token Usage

```bash
# Include JWT token in requests
curl -H "Authorization: Bearer <jwt_token>" \
     http://localhost:8080/api/protected-endpoint
```

### 2. Web Application Integration

#### Spring Security Integration

```java
@Configuration
@EnableWebSecurity
public class SecurityConfig {
    
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(authz -> authz
                .requestMatchers("/public/**").permitAll()
                .requestMatchers("/admin/**").hasRole("ADMIN")
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/login")
                .defaultSuccessUrl("/dashboard")
            );
        
        return http.build();
    }
}
```

#### JWT Filter Integration

```java
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    
    @Override
    protected void doFilterInternal(HttpServletRequest request, 
                                  HttpServletResponse response, 
                                  FilterChain filterChain) throws ServletException, IOException {
        
        String token = extractToken(request);
        if (token != null && jwtService.validateToken(token)) {
            String username = jwtService.extractUsername(token);
            // Set authentication context
        }
        
        filterChain.doFilter(request, response);
    }
}
```

### 3. Microservices Integration

#### Service-to-Service Authentication

```java
@Service
public class ExternalServiceClient {
    
    public ResponseEntity<String> callProtectedService(String jwtToken) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(jwtToken);
        
        HttpEntity<String> entity = new HttpEntity<>(headers);
        
        return restTemplate.exchange(
            "http://protected-service/api/data",
            HttpMethod.GET,
            entity,
            String.class
        );
    }
}
```

## Security Considerations

### 1. JWT Security

- **Token Expiration**: Set appropriate expiration times
- **Token Storage**: Secure storage in client applications
- **Token Rotation**: Implement token refresh mechanisms
- **HTTPS**: Always use HTTPS in production

### 2. Password Security

- **Minimum Length**: 12+ characters
- **Complexity**: Uppercase, lowercase, numbers, symbols
- **Hashing**: BCrypt with appropriate cost factor
- **Policies**: Regular password updates

### 3. Access Control

- **Principle of Least Privilege**: Grant minimum required access
- **Role Segregation**: Separate admin and user functions
- **Resource Protection**: Protect all sensitive endpoints
- **Audit Logging**: Log all authentication and authorization events

### 4. Infrastructure Security

- **Network Security**: Firewall rules, VPN access
- **Database Security**: Encrypted connections, access controls
- **Monitoring**: Log analysis, intrusion detection
- **Backup Security**: Encrypted backups, access controls

## Implementation Examples

### 1. Python Flask Client

See the complete Flask client in `examples/flask-client/` for a working example.

### 2. Node.js Integration

```javascript
const axios = require('axios');

class AuthServiceClient {
    constructor(baseUrl) {
        this.baseUrl = baseUrl;
    }
    
    async login(username, password) {
        try {
            const response = await axios.post(`${this.baseUrl}/api/login`, {
                username,
                password
            });
            return response.data.data; // JWT token
        } catch (error) {
            throw new Error('Authentication failed');
        }
    }
    
    async verifyToken(token) {
        try {
            const response = await axios.post(`${this.baseUrl}/api/verify`, {
                token
            });
            return response.data.success;
        } catch (error) {
            return false;
        }
    }
}
```

### 3. React Frontend Integration

```javascript
import { createContext, useContext, useState } from 'react';

const AuthContext = createContext();

export const AuthProvider = ({ children }) => {
    const [token, setToken] = useState(localStorage.getItem('auth_token'));
    const [user, setUser] = useState(null);
    
    const login = async (username, password) => {
        try {
            const response = await fetch('/api/login', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ username, password })
            });
            
            const data = await response.json();
            if (data.success) {
                setToken(data.data);
                localStorage.setItem('auth_token', data.data);
                return true;
            }
            return false;
        } catch (error) {
            return false;
        }
    };
    
    const logout = () => {
        setToken(null);
        setUser(null);
        localStorage.removeItem('auth_token');
    };
    
    return (
        <AuthContext.Provider value={{ token, user, login, logout }}>
            {children}
        </AuthContext.Provider>
    );
};
```

## Best Practices

### 1. Authentication

- **Token Expiration**: Set reasonable expiration times (15-60 minutes)
- **Refresh Tokens**: Implement refresh token mechanism for long sessions
- **Secure Storage**: Store tokens securely (HttpOnly cookies, secure storage)
- **Token Validation**: Always validate tokens on the server side

### 2. User Management

- **Account States**: Use appropriate account states for different scenarios
- **Password Policies**: Enforce strong password requirements
- **Account Locking**: Implement progressive account locking
- **Audit Logging**: Log all user management actions

### 3. Security

- **HTTPS**: Always use HTTPS in production
- **CORS**: Configure CORS policies appropriately
- **Rate Limiting**: Implement rate limiting for authentication endpoints
- **Monitoring**: Monitor authentication patterns and failures

### 4. Integration

- **Error Handling**: Implement proper error handling for auth failures
- **Fallback Mechanisms**: Provide fallback authentication methods
- **Testing**: Test authentication flows thoroughly
- **Documentation**: Document integration patterns and requirements

## Troubleshooting

### Common Issues

1. **Authentication Failures**
   - Verify user credentials and account state
   - Check JWT token expiration
   - Validate token signature and claims

2. **Authorization Errors**
   - Verify user roles and permissions
   - Check endpoint protection configuration
   - Validate JWT token content

3. **Connection Issues**
   - Verify Auth Service is running
   - Check network connectivity
   - Validate service URLs and ports

4. **Performance Issues**
   - Monitor database performance
   - Check JWT token size and complexity
   - Optimize authentication flows

### Debugging

1. **Enable Debug Logging**
   ```properties
   logging.level.com.authservice=DEBUG
   logging.level.org.springframework.security=DEBUG
   ```

2. **Check JWT Token Content**
   ```bash
   # Decode JWT token (header.payload.signature)
   echo "eyJhbGciOiJIUzI1NiJ9..." | cut -d'.' -f2 | base64 -d | jq
   ```

3. **Monitor Database Queries**
   ```properties
   spring.jpa.show-sql=true
   spring.jpa.properties.hibernate.format_sql=true
   ```

## Conclusion

The Spring Boot Auth Service provides a comprehensive IAM solution that can be easily integrated into various applications and architectures. By following the patterns and best practices outlined in this guide, you can implement secure, scalable authentication and authorization in your systems.

For additional support and examples, refer to:
- [API Documentation](API_SPECIFICATION.md)
- [Flask Client Example](flask-client/)
- [Spring Boot Documentation](https://spring.io/projects/spring-boot)
- [Spring Security Documentation](https://spring.io/projects/spring-security)
