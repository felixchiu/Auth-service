# 🔐 Local Auth System

A secure, on-premise authentication service with user registration, login, JWT issuance, and a Bootstrap-powered web UI. Built with Flask, SQLAlchemy, and Docker Compose.

---

## 📦 Features
- **User registration & login** (bcrypt password hashing)
- **JWT token issuance & verification**
- **Role-based access control** (admin and user types)
- **Admin dashboard** with user management capabilities
- **Bootstrap 5 UI** for login, registration, user management, and API info
- **Health check endpoint** for monitoring (no authentication required)
- **Email validation** for usernames (client-side JavaScript)
- **NIST-compliant password requirements** (12+ chars, uppercase, lowercase, numbers, symbols)
- **User state management** (active, inactive, locked, hold)
- **Account activation flow** (new users start as inactive)
- **Account locking** (3 failed login attempts)
- **Account unlock functionality**
- **MySQL database** with persistent storage
- **Dockerized** for easy deployment with automated scripts

---

## 🔒 Security Features

### Authentication & Session Management
- **Session-based authentication** for web UI access
- **8-hour session timeout** with automatic logout
- **Automatic redirect** to login for unauthenticated users
- **Session validation** on every request
- **404 error handling** redirects to login page
- **Already authenticated users** redirected to appropriate dashboard

### Email Validation
- Usernames must be valid email addresses
- Real-time client-side validation using JavaScript
- Bootstrap visual feedback for valid/invalid inputs
- Form submission blocked until valid email format

### Password Requirements (NIST Guidelines)
- **Minimum 12 characters**
- **Uppercase letters** (A-Z)
- **Lowercase letters** (a-z)
- **Numbers** (0-9)
- **Special symbols** (!@#$%^&*()_+-=[]{}|;':",./<>?)
- Real-time validation with visual feedback
- Submit button disabled until all requirements met

### User State Management
- **Active**: Normal user state, can login
- **Inactive**: New users, must activate before login
- **Locked**: Account locked after 3 failed login attempts
- **Hold**: Manual hold state (admin controlled)
- **Login attempt tracking** with automatic locking
- **Account activation** required for new registrations
- **Account unlocking** for locked accounts

### User Types & Access Control
- **Admin**: Full access to web UI including user management dashboard
- **User**: API-only access with API info page
- **Role-based redirects** after login
- **Admin-only routes** protected by decorators

---

## 🚀 Quick Start

### 1. Clone & Setup
```bash
git clone <this-repo-url>
cd auth_service
```

### 2. Build and Run
```bash
# Build Docker images
./deploy.sh

# Start services
./run.sh
```

### 3. Access the Application
- **Auth Server:** [http://localhost:5000](http://localhost:5000)
- **Health Check:** [http://localhost:5000/health](http://localhost:5000/health)

### 4. Default Admin Credentials
When the system starts for the first time, a default admin user is automatically created:

- **Username:** `admin@auth.local`
- **Password:** `AdminSecurePass123!`
- **User Type:** Admin
- **State:** Active

You can use these credentials to log in and access the admin dashboard for user management.

### 5. Available Scripts
- `./deploy.sh` - Build Docker images
- `./run.sh` - Start services
- `./clean.sh` - Remove all containers and images

---

## 🧪 Testing

### Web UI Testing
1. **Access the auth server** at [http://localhost:5000](http://localhost:5000)
2. **Test registration** with email validation and password requirements
3. **Test login** with the default admin credentials
4. **Test user management** (admin users only)
5. **Test account activation** and unlocking flows
6. **Test health check** at [http://localhost:5000/health](http://localhost:5000/health)

### API Testing Flow

#### 1. Initialize Database
```bash
curl http://localhost:5000/init-db
```

#### 2. Register a User (with email)
```bash
curl -X POST http://localhost:5000/api/register \
  -H "Content-Type: application/json" \
  -d '{"username": "user@example.com", "password": "SecurePass123!"}'
```

**Expected Response:**
```json
{"message": "User registered. Account needs activation."}
```

#### 3. Activate Account
```bash
curl -X POST http://localhost:5000/api/activate \
  -H "Content-Type: application/json" \
  -d '{"username": "user@example.com"}'
```

**Expected Response:**
```json
{"message": "Account activated successfully"}
```

#### 4. Login and Get JWT Token
```bash
curl -X POST http://localhost:5000/api/login \
  -H "Content-Type: application/json" \
  -d '{"username": "user@example.com", "password": "SecurePass123!"}'
```

**Expected Response:**
```json
{"access_token": "eyJ0eXAiOiJKV1QiLCJhbGciOiJIUzI1NiJ9..."}
```

#### 5. Test Account Locking (3 failed attempts)
```bash
# Try wrong password 3 times
curl -X POST http://localhost:5000/api/login \
  -H "Content-Type: application/json" \
  -d '{"username": "user@example.com", "password": "wrongpassword"}'
```

**Expected Response (after 3 attempts):**
```json
{"error": "Account is locked due to multiple failed login attempts"}
```

#### 6. Unlock Account
```bash
curl -X POST http://localhost:5000/api/unlock \
  -H "Content-Type: application/json" \
  -d '{"username": "user@example.com"}'
```

**Expected Response:**
```json
{"message": "Account unlocked successfully"}
```

#### 7. Verify JWT Token
```bash
curl -X POST http://localhost:5000/api/verify \
  -H "Content-Type: application/json" \
  -d '{"token": "YOUR_JWT_TOKEN_HERE"}'
```

**Expected Response:**
```json
{"sub": "user@example.com", "exp": 1234567890}
```

#### 8. Access Protected User List
```bash
curl -X GET http://localhost:5000/api/users \
  -H "Authorization: Bearer YOUR_JWT_TOKEN_HERE"
```

**Expected Response:**
```json
[
  {
    "id": 1, 
    "username": "user@example.com", 
    "created_at": "2025-07-08T23:00:00",
    "state": "active",
    "login_attempts": 0,
    "user_type": "user"
  }
]
```

#### 9. Test Invalid Token
```bash
curl -X GET http://localhost:5000/api/users \
  -H "Authorization: Bearer invalid_token"
```

**Expected Response:**
```json
{"error": "Invalid token"}
```

---

## 🗂️ Project Structure
```
.
├── auth_server/
│   ├── app.py           # Flask API (register, login, verify, users)
│   ├── models.py        # SQLAlchemy User model
│   ├── __init__.py      # DB init
│   └── templates/       # HTML templates (login, register, users, api_info)
├── requirements.txt     # Python dependencies
├── Dockerfile           # Build auth server
├── docker-compose.yml   # Orchestration (auth_server, mysql)
├── deploy.sh           # Build Docker images
├── run.sh              # Start services
└── clean.sh            # Remove containers and images
```

---

## 🔩 API Endpoints

### GET `/health`
- Health check endpoint (no authentication required)
- Returns service status and database connectivity
- Checks database connection and table existence
- Response: `{ "status": "healthy", "timestamp": "...", "service": "auth_server", "database": "connected", "tables": "tables_exist" }`
- Returns 503 with error details if database is unavailable

### POST `/register`
- Registers a new user (state: inactive)
- `{ "username": "user@example.com", "password": "SecurePass123!" }`

### POST `/login`
- Authenticates and issues a JWT
- `{ "username": "user@example.com", "password": "SecurePass123!" }`
- Response: `{ "access_token": "<JWT>" }`

### POST `/activate`
- Activates an inactive account
- `{ "username": "user@example.com" }`

### POST `/unlock`
- Unlocks a locked account
- `{ "username": "user@example.com" }`

### POST `/verify`
- Validates JWT and returns user info
- `{ "token": "<JWT>" }`

### GET `/users`
- Returns user list with states (JWT required in `Authorization: Bearer <token>` header)

---

## 🧰 Environment Variables

- `SECRET_KEY` (auth_server) - Flask secret for JWT signing
- `DATABASE_URL` (auth_server) - MySQL database URI

Set in `.env` files or via docker-compose environment variables.

---

## 🛡️ Security
- **Passwords hashed with bcrypt**
- **JWTs signed with HS256**
- **User list protected by JWT**
- **SQLAlchemy ORM for DB safety**
- **Email validation for usernames**
- **NIST-compliant password requirements**
- **Account state management**
- **Automatic account locking**
- **Login attempt tracking**
- **Role-based access control**
- **Admin-only route protection**
- **Session-based authentication for web UI**
- **Automatic session timeout (8 hours)**
- **Comprehensive redirect protection**

---

## 🧪 Testing
- **Web UI testing** - Register, login, and manage users via the web client
- **API testing** - Use Postman/curl for comprehensive API testing
- **Email validation** - Test real-time validation in registration form
- **Password requirements** - Test NIST-compliant password validation
- **Account flows** - Test activation, locking, and unlocking processes
- **Role-based access** - Test admin vs user access patterns

---

## 📈 Future Enhancements
- **Refresh tokens** for better security
- **Multi-factor authentication** (MFA)
- **Enhanced admin dashboard** with user analytics
- **Rate limiting** and DDoS protection
- **Audit logging** for security events
- **Password reset functionality**
- **Email notifications** for account events

---

## 📝 License
MIT (or specify your license) 