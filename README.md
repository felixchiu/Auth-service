# 🔐 Spring Boot Authentication Service

A secure, enterprise-grade authentication service built with Spring Boot, featuring user registration, login, JWT issuance, and a modern Bootstrap-powered web UI. Built with Spring Boot, Spring Security, Spring Data JPA, and Thymeleaf.

---

## 🚀 Features

### Core Authentication
- **User registration & login** with bcrypt password hashing
- **JWT token issuance & verification** with configurable expiration
- **Role-based access control** (Admin and User types)
- **Session management** with configurable timeout
- **Account state management** (Active, Inactive, Locked, Hold)

### Security Features
- **Spring Security** integration with custom authentication
- **Password validation** following NIST guidelines (12+ chars, uppercase, lowercase, numbers, symbols)
- **Account locking** after 3 failed login attempts
- **Email validation** for usernames
- **CSRF protection** for web forms
- **Session fixation protection**

### Web Interface
- **Admin dashboard** with user management capabilities
- **Bootstrap 5 UI** for modern, responsive design
- **Thymeleaf templates** for server-side rendering
- **Real-time validation** with client-side JavaScript
- **User management** (create, activate, unlock, delete)

### API Endpoints
- **RESTful API** for programmatic access
- **JWT-based authentication** for API requests
- **Health check endpoint** for monitoring
- **Standardized response format** with error handling

### Database & Persistence
- **MySQL database** with persistent storage
- **Spring Data JPA** for data access
- **Automatic schema generation** with Hibernate
- **Connection pooling** and transaction management

---

## 🛠️ Technology Stack

### Spring Boot Family
- **Spring Boot 3.2.0** - Main framework
- **Spring Security** - Authentication and authorization
- **Spring Data JPA** - Data persistence
- **Spring Web** - REST API and web controllers
- **Spring Session** - Session management
- **Spring Validation** - Input validation

### Frontend & UI
- **Thymeleaf** - Server-side templating
- **Bootstrap 5** - CSS framework
- **Font Awesome** - Icons
- **JavaScript** - Client-side validation

### Database & Security
- **MySQL 8.0** - Database
- **Hibernate** - ORM framework
- **BCrypt** - Password hashing
- **JWT** - Token-based authentication

### Build & Deployment
- **Maven** - Build tool
- **Docker** - Containerization
- **Docker Compose** - Multi-container orchestration

---

## 🏗️ System Architecture & Design

### Architecture Overview
The application follows a **layered architecture pattern** with clear separation of concerns, implementing **Domain-Driven Design (DDD)** principles and **SOLID** design patterns.

```
┌─────────────────────────────────────────────────────────────┐
│                    Presentation Layer                       │
├─────────────────────────────────────────────────────────────┤
│  Web Controllers (Thymeleaf)  │  REST API Controllers     │
│  • WebController              │  • ApiController          │
│  • Thymeleaf Templates       │  • JSON Responses         │
└─────────────────────────────────────────────────────────────┘
┌─────────────────────────────────────────────────────────────┐
│                     Business Layer                          │
├─────────────────────────────────────────────────────────────┤
│  Services                    │  DTOs                      │
│  • UserService              │  • UserRegistrationDto     │
│  • AuthService              │  • LoginDto                │
│  • JwtService               │  • ApiResponse             │
└─────────────────────────────────────────────────────────────┘
┌─────────────────────────────────────────────────────────────┐
│                    Data Access Layer                        │
├─────────────────────────────────────────────────────────────┤
│  Repositories               │  Entities                   │
│  • UserRepository           │  • User                     │
│  • JPA/Hibernate           │  • JPA Annotations          │
└─────────────────────────────────────────────────────────────┘
┌─────────────────────────────────────────────────────────────┐
│                    Infrastructure Layer                      │
├─────────────────────────────────────────────────────────────┤
│  Database (MySQL)           │  Configuration              │
│  • Connection Pooling       │  • SecurityConfig          │
│  • Transaction Management   │  • JpaConfig               │
└─────────────────────────────────────────────────────────────┘
```

### Design Patterns Implemented

#### 1. **Repository Pattern**
- **UserRepository** extends `JpaRepository<User, Long>`
- Provides data access abstraction
- Enables easy testing with mock repositories
- Follows Spring Data JPA conventions

#### 2. **Service Layer Pattern**
- **UserService**: Handles user management operations
- **AuthService**: Manages authentication and authorization
- **JwtService**: Handles JWT token operations
- Business logic encapsulation and transaction management

#### 3. **DTO Pattern**
- **UserRegistrationDto**: Input validation for user registration
- **LoginDto**: Login request data
- **ApiResponse<T>**: Standardized API response wrapper
- Separation of presentation and domain models

#### 4. **Factory Pattern**
- **ApiResponse** static factory methods for success/error responses
- Consistent response format across all API endpoints

#### 5. **Strategy Pattern**
- **PasswordEncoder** interface with BCrypt implementation
- **UserState** and **UserType** enums for different strategies

### Security Architecture

#### Authentication Flow
```
1. User submits credentials → WebController/LoginDto
2. Validation → Bean Validation annotations
3. Authentication → AuthService.authenticateUser()
4. Password verification → BCrypt password encoder
5. JWT generation → JwtService.generateToken()
6. Session creation → Spring Security session management
```

#### Authorization Matrix
| Endpoint | Admin | User | Guest | Authentication |
|----------|-------|------|-------|----------------|
| `/` | ✅ | ✅ | ✅ | Session |
| `/login` | ✅ | ✅ | ✅ | None |
| `/admin/users` | ✅ | ❌ | ❌ | Session + Role |
| `/api/users` | ✅ | ❌ | ❌ | JWT + Role |
| `/api/health` | ✅ | ✅ | ✅ | None |

#### Security Layers
1. **Input Validation**: Bean Validation + Custom validation
2. **Authentication**: Spring Security + Custom UserDetailsService
3. **Authorization**: Role-based access control
4. **Session Management**: Configurable timeout + security
5. **Data Protection**: BCrypt hashing + JWT signing

### Data Model Design

#### User Entity
```java
@Entity
@Table(name = "users")
public class User {
    // Core fields
    private Long id;
    private String username;        // Email format
    private String passwordHash;    // BCrypt hashed
    
    // State management
    private UserState state;        // ACTIVE, INACTIVE, LOCKED, HOLD
    private Integer loginAttempts;  // Failed login counter
    private LocalDateTime lastLoginAttempt;
    
    // Role and metadata
    private UserType userType;      // ADMIN, USER
    private LocalDateTime createdAt;
}
```

#### State Machine
```
INACTIVE ──[activate]──→ ACTIVE ──[3 failed logins]──→ LOCKED
   ↑                          ↑                           │
   │                          │                           │
   └──[admin unlock]──────────┴──[admin unlock]───────────┘
```

### API Design Principles

#### RESTful Design
- **Resource-based URLs**: `/api/users`, `/api/register`
- **HTTP method semantics**: GET, POST, PUT, DELETE
- **Status codes**: 200, 201, 400, 401, 403, 500
- **Content negotiation**: JSON for API, HTML for web

#### Response Standardization
```json
{
  "message": "Operation result message",
  "data": { /* response data */ },
  "timestamp": "2024-01-01T00:00:00",
  "success": true
}
```

#### Error Handling
- **Global exception handling** with consistent error responses
- **Validation errors** with field-level details
- **Business logic errors** with meaningful messages
- **Security errors** without information leakage

### Configuration Management

#### Environment-based Configuration
```yaml
# Development
spring:
  jpa:
    show-sql: true
    hibernate:
      ddl-auto: update

# Production
spring:
  jpa:
    show-sql: false
    hibernate:
      ddl-auto: validate
```

#### Externalized Configuration
- **Environment variables** for sensitive data
- **Profile-based configuration** for different environments
- **Docker Compose** for service orchestration
- **Health checks** for service monitoring

### Performance Considerations

#### Database Optimization
- **Connection pooling** with HikariCP
- **JPA query optimization** with proper indexing
- **Transaction management** with appropriate isolation levels
- **Lazy loading** for entity relationships

#### Caching Strategy
- **Session caching** with Spring Session
- **JWT token caching** for validation
- **User entity caching** for frequent lookups
- **Query result caching** for read-heavy operations

#### Scalability Features
- **Stateless JWT authentication** for horizontal scaling
- **Database connection pooling** for concurrent users
- **Asynchronous processing** for non-critical operations
- **Health monitoring** for load balancing

### Testing Strategy

#### Test Pyramid
```
    /\
   /  \     E2E Tests (few)
  /____\    Integration Tests (some)
 /______\   Unit Tests (many)
```

#### Testing Layers
1. **Unit Tests**: Service methods, utilities
2. **Integration Tests**: Repository, controller integration
3. **End-to-End Tests**: Complete user workflows
4. **Security Tests**: Authentication, authorization

#### Test Data Management
- **Test profiles** for different environments
- **In-memory database** for unit tests
- **Test containers** for integration tests
- **Mock services** for external dependencies

### Deployment Architecture

#### Container Strategy
```
┌─────────────────┐    ┌─────────────────┐
│   Web Browser  │    │   API Clients   │
└─────────┬───────┘    └─────────┬───────┘
          │                      │
          └──────────┬───────────┘
                     │
          ┌─────────▼─────────┐
          │   Load Balancer   │
          │   (Future)        │
          └─────────┬─────────┘
                     │
          ┌─────────▼─────────┐
          │  Spring Boot App  │
          │  (Port 8080)      │
          └─────────┬─────────┘
                     │
          ┌─────────▼─────────┐
          │     MySQL 8.0     │
          │   (Port 3306)     │
          └───────────────────┘
```

#### Environment Strategy
- **Development**: Local Docker Compose
- **Staging**: Cloud deployment with test data
- **Production**: Multi-instance deployment with load balancing

### Monitoring & Observability

#### Health Checks
- **Application health**: Spring Boot Actuator
- **Database connectivity**: Custom health indicators
- **Service dependencies**: Docker health checks
- **External service status**: API endpoint monitoring

#### Logging Strategy
- **Structured logging** with consistent format
- **Log levels**: DEBUG, INFO, WARN, ERROR
- **Security events**: Authentication, authorization, failures
- **Performance metrics**: Response times, database queries

#### Metrics Collection
- **Application metrics**: Request counts, response times
- **Business metrics**: User registrations, login attempts
- **Infrastructure metrics**: Memory usage, CPU utilization
- **Custom metrics**: Failed login attempts, account locks

---

## 🚀 Quick Start

### Prerequisites
- **Java 17** or higher
- **Docker** and **Docker Compose**
- **Maven** (or use the included Maven wrapper)

### 1. Clone & Setup
```bash
git clone <this-repo-url>
cd auth_service
```

### 2. Build and Run
```bash
# Build the application and Docker image
./deploy.sh

# Start services
./run.sh
```

### 3. Access the Application
- **Web UI:** [http://localhost:8080](http://localhost:8080)
- **Health Check:** [http://localhost:8080/api/health](http://localhost:8080/api/health)
- **API Base:** [http://localhost:8080/api](http://localhost:8080/api)

### 4. Default Admin Credentials
When the system starts for the first time, a default admin user is automatically created:

- **Username:** `admin@auth.local`
- **Password:** `AdminSecurePass123!`
- **User Type:** Admin
- **State:** Active

### 5. Available Scripts
- `./deploy.sh` - Build application and Docker image
- `./run.sh` - Start services with Docker Compose
- `./clean.sh` - Remove containers, images, and build artifacts

---

## 🧪 Testing

### Web UI Testing
1. **Access the application** at [http://localhost:8080](http://localhost:8080)
2. **Login with admin credentials** to access the dashboard
3. **Test user registration** with email validation and password requirements
4. **Test user management** (create, activate, unlock, delete)
5. **Test account flows** (activation, locking, unlocking)

### API Testing

#### 1. Health Check
```bash
curl http://localhost:8080/api/health
```

#### 2. Register a User
```bash
curl -X POST http://localhost:8080/api/register \
  -H "Content-Type: application/json" \
  -d '{"username": "user@example.com", "password": "SecurePass123!"}'
```

#### 3. Login and Get JWT Token
```bash
curl -X POST http://localhost:8080/api/login \
  -H "Content-Type: application/json" \
  -d '{"username": "user@example.com", "password": "SecurePass123!"}'
```

#### 4. Activate Account
```bash
curl -X POST http://localhost:8080/api/activate \
  -H "Content-Type: application/json" \
  -d '{"username": "user@example.com"}'
```

#### 5. Use JWT Token
```bash
curl -X GET http://localhost:8080/api/users \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

---

## 📚 Documentation

### API Documentation
- **[API Specification](examples/API_SPECIFICATION.md)** - Complete API reference with examples
- **[IAM Implementation Guide](examples/IAM_IMPLEMENTATION_GUIDE.md)** - Guide for using as IAM solution

### Client Examples
- **[Flask Client](examples/flask-client/)** - Python Flask application demonstrating integration
- **[Swagger UI](http://localhost:8080/swagger-ui/index.html)** - Interactive API documentation

### JWT Model
The service uses JWT tokens with the following structure:
```json
{
  "sub": "username@domain.com",
  "iat": 1642248000,
  "exp": 1642251600,
  "userType": "ADMIN",
  "userId": 1
}
```

## 🗂️ Project Structure

```
src/
├── main/
│   ├── java/com/authservice/
│   │   ├── AuthServiceApplication.java    # Main Spring Boot class
│   │   ├── config/                        # Configuration classes
│   │   │   ├── SecurityConfig.java        # Spring Security configuration
│   │   │   ├── JpaConfig.java            # JPA configuration
│   │   │   ├── OpenApiConfig.java        # Swagger/OpenAPI configuration
│   │   │   └── DataInitializer.java      # Data initialization
│   │   ├── controller/                    # Controllers
│   │   │   ├── ApiController.java         # REST API endpoints
│   │   │   └── WebController.java         # Web UI endpoints
│   │   ├── dto/                          # Data Transfer Objects
│   │   │   ├── UserRegistrationDto.java   # User registration data
│   │   │   ├── LoginDto.java              # Login data
│   │   │   ├── ChangePasswordDto.java     # Password change data
│   │   │   └── ApiResponse.java           # Standardized API responses
│   │   ├── model/                         # Entity classes
│   │   │   └── User.java                 # User entity
│   │   ├── repository/                    # Data access layer
│   │   │   └── UserRepository.java        # User repository
│   │   └── service/                       # Business logic
│   │       ├── UserService.java           # User management
│   │       ├── AuthService.java           # Authentication logic
│   │       └── JwtService.java            # JWT operations
│   └── resources/
│       ├── application.yml                # Application configuration
│       └── templates/                     # Thymeleaf templates
│           ├── login.html                 # Login page
│           ├── register.html              # User registration
│           ├── users.html                 # User management
│           ├── activate.html              # Account activation
│           ├── unlock.html                # Account unlocking
│           ├── change_password.html       # Password change
│           └── api_info.html              # API documentation
├── examples/                              # Integration examples
│   ├── flask-client/                      # Python Flask client
│   ├── API_SPECIFICATION.md               # API documentation
│   └── IAM_IMPLEMENTATION_GUIDE.md       # IAM implementation guide
├── pom.xml                                # Maven dependencies
├── Dockerfile                             # Docker configuration
├── docker-compose.yml                     # Service orchestration
├── deploy.sh                              # Build and deploy script
├── run.sh                                 # Start services script
└── clean.sh                               # Cleanup script
```

---

## 🔩 API Endpoints

### Authentication Endpoints
- **POST** `/api/register` - Register new user
- **POST** `/api/login` - Authenticate and get JWT token
- **POST** `/api/activate` - Activate inactive account
- **POST** `/api/unlock` - Unlock locked account
- **POST** `/api/verify` - Verify JWT token

### User Management Endpoints
- **GET** `/api/users` - List all users (Admin only, JWT required)
- **GET** `/api/health` - Health check (no authentication required)

### Web UI Endpoints
- **GET** `/` - Redirect to login
- **GET** `/login` - Login page
- **POST** `/login` - Process login
- **GET** `/logout` - Logout and clear session
- **GET** `/register` - User registration page (Admin only)
- **POST** `/register` - Process user registration
- **GET** `/admin/users` - User management dashboard (Admin only)
- **POST** `/admin/delete-user/{id}` - Delete user (Admin only)
- **GET** `/activate` - Account activation page (Admin only)
- **POST** `/activate` - Process account activation
- **GET** `/unlock` - Account unlocking page (Admin only)
- **POST** `/unlock` - Process account unlocking
- **GET** `/api-info` - API documentation page

---

## ⚙️ Configuration

### Application Properties (`application.yml`)
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/auth_service
    username: root
    password: password
  
  jpa:
    hibernate:
      ddl-auto: update
    show-sql: true
  
  session:
    timeout: 8h

jwt:
  secret: your-secret-key-here
  expiration: 3600000  # 1 hour in milliseconds

server:
  port: 8080
```

### Environment Variables
- `SPRING_DATASOURCE_URL` - Database connection URL
- `SPRING_DATASOURCE_USERNAME` - Database username
- `SPRING_DATASOURCE_PASSWORD` - Database password
- `JWT_SECRET` - JWT signing secret
- `JWT_EXPIRATION` - JWT expiration time in milliseconds

---

## 🛡️ Security Features

### Authentication & Authorization
- **Spring Security** integration with custom authentication
- **Session-based authentication** for web UI
- **JWT-based authentication** for API access
- **Role-based access control** (Admin/User)
- **Password hashing** with BCrypt

### Input Validation
- **Bean Validation** annotations for DTOs
- **Email validation** for usernames
- **Password strength requirements** (NIST-compliant)
- **Client-side validation** with JavaScript
- **Server-side validation** for security

### Session Management
- **Configurable session timeout** (default: 8 hours)
- **Session fixation protection**
- **Automatic logout** on session expiration
- **Single session per user** enforcement

### Account Security
- **Automatic account locking** after 3 failed attempts
- **Account state management** (Active, Inactive, Locked, Hold)
- **Account activation requirement** for new registrations
- **Account unlocking** functionality for administrators

---

## 🧪 Testing & Development

### Local Development
```bash
# Run with Maven
./mvnw spring-boot:run

# Run tests
./mvnw test

# Build JAR
./mvnw clean package
```

### Docker Development
```bash
# Build and start services
docker-compose up -d

# View logs
docker-compose logs -f

# Stop services
docker-compose down
```

### Database Management
- **Automatic schema generation** with Hibernate
- **Data initialization** on startup
- **Default admin user** creation
- **Persistent data storage** with MySQL

---

## 📈 Future Enhancements

### Security Improvements
- **Multi-factor authentication** (MFA)
- **Refresh tokens** for better security
- **Rate limiting** and DDoS protection
- **Audit logging** for security events
- **Password reset functionality**

### Feature Additions
- **Email notifications** for account events
- **Enhanced admin dashboard** with analytics
- **User profile management**
- **API rate limiting**
- **OAuth2 integration**

### Performance & Scalability
- **Caching** with Redis
- **Load balancing** support
- **Horizontal scaling** capabilities
- **Performance monitoring** and metrics

---

## 📝 License
MIT License - see LICENSE file for details

---

## 🤝 Contributing
Contributions are welcome! Please feel free to submit a Pull Request.

---

## 📞 Support
For support and questions, please open an issue in the GitHub repository. 