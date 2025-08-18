# Examples Directory

This directory contains comprehensive examples and documentation for using the Spring Boot Auth Service as an IAM solution.

## 📁 Directory Structure

```
examples/
├── README.md                           # This file
├── API_SPECIFICATION.md                # Complete API documentation
├── IAM_IMPLEMENTATION_GUIDE.md         # IAM implementation guide
└── flask-client/                       # Python Flask integration example
    ├── app.py                          # Main Flask application
    ├── requirements.txt                # Python dependencies
    ├── run.sh                          # Run script for Unix/Linux
    ├── env.example                     # Environment variables template
    ├── README.md                       # Flask client documentation
    └── templates/                      # HTML templates
        ├── base.html                   # Base template
        ├── index.html                  # Home page
        ├── login.html                  # Login form
        ├── dashboard.html              # User dashboard
        ├── register.html               # User registration
        └── change_password.html        # Password change form
```

## 🚀 Quick Start

### 1. Start the Auth Service

```bash
# From the project root
./run.sh
```

The Auth Service will be available at http://localhost:8080

### 2. Access Swagger Documentation

Open your browser and navigate to:
```
http://localhost:8080/swagger-ui/index.html
```

This provides interactive API documentation where you can:
- View all available endpoints
- Test API calls directly
- See request/response schemas
- Authenticate with JWT tokens

### 3. Run the Flask Client Example

```bash
# Navigate to Flask client directory
cd examples/flask-client

# Run the client (Unix/Linux)
./run.sh

# Or manually
python3 app.py
```

The Flask client will be available at http://localhost:5000

## 📚 Documentation

### API Specification
**[API_SPECIFICATION.md](API_SPECIFICATION.md)** provides:
- Complete endpoint documentation
- Request/response examples
- Authentication details
- Error handling
- Code examples in multiple languages

### IAM Implementation Guide
**[IAM_IMPLEMENTATION_GUIDE.md](IAM_IMPLEMENTATION_GUIDE.md)** covers:
- Architecture overview
- Integration patterns
- Security considerations
- Best practices
- Troubleshooting guide

## 🔧 Integration Examples

### Flask Client Features

The Flask client demonstrates:
- **JWT Authentication**: Login/logout with JWT tokens
- **User Management**: Register new users (admin only)
- **Password Management**: Secure password changes
- **Role-Based Access**: Different views for admin/user roles
- **Session Management**: Flask-Login integration

### Key Integration Points

1. **Authentication Flow**
   ```
   Client → POST /api/login → JWT Token → Protected Resources
   ```

2. **Token Usage**
   ```python
   headers = {"Authorization": f"Bearer {jwt_token}"}
   response = requests.post("/api/register", headers=headers, ...)
   ```

3. **Error Handling**
   ```python
   if response.status_code == 200:
       data = response.json()
       if data.get('success'):
           # Handle success
       else:
           # Handle error
   ```

## 🌐 API Endpoints

| Endpoint | Method | Description | Auth Required |
|----------|--------|-------------|---------------|
| `/api/health` | GET | Service health check | No |
| `/api/login` | POST | User authentication | No |
| `/api/verify` | POST | Token verification | No |
| `/api/register` | POST | User registration | Admin |
| `/api/activate` | POST | Account activation | Admin |
| `/api/unlock` | POST | Account unlocking | Admin |
| `/api/change-password` | POST | Password change | Yes |

## 🔐 Authentication

### JWT Token Structure
```json
{
  "sub": "username@domain.com",
  "iat": 1642248000,
  "exp": 1642251600,
  "userType": "ADMIN",
  "userId": 1
}
```

### Usage in Headers
```
Authorization: Bearer <jwt_token>
```

## 🛡️ Security Features

- **Password Policies**: Minimum 12 characters
- **Account Locking**: Automatic after failed attempts
- **Role-Based Access**: ADMIN vs USER privileges
- **JWT Security**: Configurable expiration and signing
- **CSRF Protection**: Built-in CSRF protection
- **Session Management**: Configurable session policies

## 🧪 Testing

### Manual Testing
1. Start the Auth Service
2. Access Swagger UI at http://localhost:8080/swagger-ui/index.html
3. Test endpoints with the interactive interface

### Automated Testing
1. Run the Flask client
2. Navigate to http://localhost:5000
3. Test the complete user flow

### API Testing with curl
```bash
# Health check
curl http://localhost:8080/api/health

# Login
curl -X POST http://localhost:8080/api/login \
  -H "Content-Type: application/json" \
  -d '{"username": "admin@auth.local", "password": "AdminSecurePass123!"}'

# Use token for protected endpoints
curl -X POST http://localhost:8080/api/register \
  -H "Authorization: Bearer <your_jwt_token>" \
  -H "Content-Type: application/json" \
  -d '{"username": "user@example.com", "password": "Password123!", "userType": "USER"}'
```

## 🔧 Configuration

### Environment Variables
```bash
# Flask Client
FLASK_SECRET_KEY=your-secret-key
AUTH_SERVICE_URL=http://localhost:8080
FLASK_ENV=development
FLASK_DEBUG=true

# Auth Service
spring.datasource.url=jdbc:mysql://localhost:3306/auth_service
spring.datasource.username=root
spring.datasource.password=password
jwt.secret=your-jwt-secret
jwt.expiration=3600000
```

## 🚀 Production Considerations

### Security
- Use HTTPS in production
- Change default secrets and passwords
- Implement rate limiting
- Enable audit logging
- Use secure session management

### Performance
- Configure connection pooling
- Optimize database queries
- Implement caching strategies
- Monitor resource usage

### Monitoring
- Health check endpoints
- Application metrics
- Log aggregation
- Alert systems

## 🤝 Contributing

To add new examples or improve existing ones:

1. **Follow the existing structure**
2. **Include comprehensive documentation**
3. **Provide working code examples**
4. **Test thoroughly before submitting**
5. **Update this README if needed**

## 📞 Support

For questions and support:
- Check the documentation files
- Review the API specification
- Test with the provided examples
- Check application logs for debugging

## 🔗 Related Links

- [Main Project README](../README.md)
- [Spring Boot Documentation](https://spring.io/projects/spring-boot)
- [Spring Security Documentation](https://spring.io/projects/spring-security)
- [JWT Documentation](https://jwt.io/)
- [Flask Documentation](https://flask.palletsprojects.com/)
