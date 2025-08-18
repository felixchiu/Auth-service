# Flask Auth Client

A demonstration Flask application that integrates with the Spring Boot Auth Service, showcasing how to use it as an IAM (Identity and Access Management) solution.

## Features

- **User Authentication**: Login/logout using JWT tokens from the Auth Service
- **User Registration**: Admin-only user registration (requires admin privileges)
- **Password Management**: Secure password change functionality
- **Role-Based Access Control**: Different views and actions based on user type
- **Session Management**: Flask-Login integration with JWT tokens

## Prerequisites

- Python 3.8+
- Flask and required dependencies
- Running Spring Boot Auth Service (default: http://localhost:8080)

## Installation

1. **Clone or navigate to this directory:**
   ```bash
   cd examples/flask-client
   ```

2. **Install dependencies:**
   ```bash
   pip install -r requirements.txt
   ```

3. **Set up environment variables:**
   ```bash
   cp env.example .env
   # Edit .env with your configuration
   ```

4. **Ensure the Auth Service is running:**
   - Start the Spring Boot Auth Service
   - Verify it's accessible at http://localhost:8080

## Configuration

Edit the `.env` file with your settings:

```bash
# Flask secret key (change in production)
FLASK_SECRET_KEY=your-super-secret-key-change-in-production

# Auth Service URL
AUTH_SERVICE_URL=http://localhost:8080

# Flask environment
FLASK_ENV=development
FLASK_DEBUG=true
```

## Running the Application

```bash
python app.py
```

The Flask app will start on http://localhost:5000

## Usage

1. **Access the application**: Navigate to http://localhost:5000
2. **Login**: Use credentials from your Auth Service (e.g., admin@auth.local)
3. **Explore features**: 
   - Dashboard (authenticated users)
   - User registration (admin only)
   - Password change
   - Logout

## API Integration

The Flask app demonstrates integration with the Auth Service through:

- **Authentication**: `POST /api/login` to get JWT tokens
- **User Registration**: `POST /api/register` (admin only)
- **Password Change**: `POST /api/change-password`
- **Token Verification**: `POST /api/verify`
- **Health Check**: `GET /api/health`

## Security Features

- JWT token-based authentication
- Password requirements (minimum 12 characters)
- Role-based access control
- Secure session management
- CSRF protection (Flask-WTF)

## Architecture

```
Flask App (Port 5000) ←→ Spring Boot Auth Service (Port 8080)
     ↓
- User Interface (Templates)
- Business Logic (Routes)
- Authentication (JWT Tokens)
- Session Management
```

## Testing

1. **Start the Auth Service** (Spring Boot app)
2. **Start the Flask client**: `python app.py`
3. **Navigate to** http://localhost:5000
4. **Login** with admin credentials
5. **Test features** like user registration and password change

## Troubleshooting

- **Connection errors**: Ensure the Auth Service is running and accessible
- **Authentication failures**: Verify credentials and Auth Service status
- **Port conflicts**: Change Flask port in `app.py` if needed

## Production Considerations

- Change `FLASK_SECRET_KEY` to a secure random value
- Set `FLASK_ENV=production` and `FLASK_DEBUG=false`
- Use HTTPS in production
- Implement proper logging and monitoring
- Consider using a production WSGI server (Gunicorn, uWSGI)
