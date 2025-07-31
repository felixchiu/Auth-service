
# 🔧 Technical Design Specification: Local Auth System

## 📘 Overview

This system provides a secure, on-premise authentication service with user registration, login, token issuance, and token verification. It consists of:

- **Authorization Server**: Handles user registration, password hashing, JWT token issuance, and validation.
- **Web Client**: A protected application that relies on token authentication for secure access.
- **Encrypted Database**: Stores user credentials securely using salted hashes (bcrypt).
- **Transport Layer**: Stateless JWT-based communication over HTTP/HTTPS.

---

## 🔩 System Components

### 1. **Authorization Server (Flask App)**

#### Responsibilities:
- Handle registration at `/register`
- Handle login at `/login`
- Issue JWT tokens
- Provide `/verify` endpoint for token validation

#### Technologies:
- `Flask` – API framework
- `PyJWT` – Token encoding/decoding
- `Passlib (bcrypt)` – Secure password hashing
- `SQLite` – Lightweight database (encrypted)
- `SQLAlchemy` – ORM
- `python-dotenv` – Config management

---

### 2. **Encrypted User Database**

#### Design:
- Stores hashed passwords (not raw passwords)
- Uses `bcrypt` to hash passwords
- Password column is a `VARCHAR(128)`
- Optional full DB encryption using SQLite + [SQLCipher](https://www.zetetic.net/sqlcipher/) in production

#### Schema:
```sql
CREATE TABLE users (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    username TEXT UNIQUE NOT NULL,
    password_hash TEXT NOT NULL,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP
);
```

---

### 3. **Web Client (Flask App)**

#### Responsibilities:
- Present login/registration UI
- Send user credentials to Auth Server
- Store and send JWT token for protected access
- Render protected page after successful login

---

## 🔐 Security Design

| Feature                     | Approach                         |
|-----------------------------|----------------------------------|
| **Password Storage**        | Salted `bcrypt` hashes (passlib)|
| **Token**                   | Signed JWT (HS256, exp+sub)     |
| **Session Management**      | Flask session (secure cookies)  |
| **Transport Security**      | HTTPS (recommended for prod)    |
| **SQL Injection Prevention**| Parameterized queries via ORM   |

---

## 🔄 API Endpoints

### **POST /register**
Registers a new user

```json
Request:
{
  "username": "alice",
  "password": "password123"
}

Response:
201 Created or 409 Conflict (if duplicate)
```

### **POST /login**
Authenticates and issues a JWT

```json
Request:
{
  "username": "alice",
  "password": "password123"
}

Response:
{
  "access_token": "<JWT>"
}
```

### **POST /verify**
Validates JWT and returns user info

```json
Request:
{
  "token": "<JWT>"
}

Response:
{
  "sub": "alice",
  "exp": "...",
  ...
}
```

---

## 🧪 Testing & Validation

| Test Case                        | Expected Result                    |
|----------------------------------|------------------------------------|
| Register new user                | 201 Created                        |
| Register existing user           | 409 Conflict                       |
| Login with correct credentials   | 200 + JWT                          |
| Login with wrong credentials     | 401 Unauthorized                   |
| Access protected route with JWT  | 200 OK (username displayed)        |
| Expired/Invalid JWT              | 401 Unauthorized                   |

---

## 📦 Deployment Notes

- **Dev**: Run via `flask run`
- **Prod**: Use `gunicorn` + `nginx` reverse proxy
- **Database Encryption** (optional):
  - Use SQLCipher (for full encryption)
  - Or file-level encryption (Linux fscrypt, LUKS)
- **HTTPS**: Use certbot/Let's Encrypt or behind reverse proxy with TLS

---

## 🧰 Folder Structure

```
.
├── auth_server/
│   ├── app.py
│   ├── models.py
│   ├── db.sqlite3
│   └── .env
├── web_client/
│   ├── app.py
│   └── templates/
│       ├── login.html
│       └── register.html
├── requirements.txt
```

---

## 📈 Future Enhancements

| Feature                        | Description |
|-------------------------------|-------------|
| Refresh tokens                | Long-lived sessions |
| Multi-factor auth            | Email/SMS OTP |
| OAuth 2.0 Full Compliance     | Support full auth code flow |
| Admin management dashboard    | Approve/block accounts |
| Rate limiting / IP banning    | Prevent brute-force attacks |
