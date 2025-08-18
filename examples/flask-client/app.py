#!/usr/bin/env python3
"""
Flask Client Application for Auth Service
Demonstrates integration with the Spring Boot Auth Service
"""

import os
import requests
from flask import Flask, render_template, request, redirect, url_for, flash, session
from flask_login import LoginManager, UserMixin, login_user, logout_user, login_required, current_user
from werkzeug.security import generate_password_hash, check_password_hash
from dotenv import load_dotenv

# Load environment variables
load_dotenv()

app = Flask(__name__)
app.secret_key = os.getenv('FLASK_SECRET_KEY', 'dev-secret-key-change-in-production')

# Auth Service Configuration
AUTH_SERVICE_BASE_URL = os.getenv('AUTH_SERVICE_URL', 'http://localhost:8080')
AUTH_SERVICE_API_BASE = f"{AUTH_SERVICE_BASE_URL}/api"

# Flask-Login setup
login_manager = LoginManager()
login_manager.init_app(app)
login_manager.login_view = 'login'

class User(UserMixin):
    def __init__(self, user_id, username, user_type, state):
        self.id = user_id
        self.username = username
        self.user_type = user_type
        self.state = state

@login_manager.user_loader
def load_user(user_id):
    if 'user_data' in session:
        user_data = session['user_data']
        return User(
            user_id=user_data.get('id'),
            username=user_data.get('username'),
            user_type=user_data.get('user_type'),
            state=user_data.get('state')
        )
    return None

def get_auth_token(username, password):
    """Authenticate with the auth service and get JWT token and user info"""
    try:
        response = requests.post(
            f"{AUTH_SERVICE_API_BASE}/login",
            json={"username": username, "password": password},
            timeout=10
        )
        
        if response.status_code == 200:
            data = response.json()
            if data.get('success'):
                return data.get('data'), None
            else:
                return None, data.get('message', 'Authentication failed')
        else:
            return None, f"HTTP {response.status_code}: {response.text}"
            
    except requests.exceptions.RequestException as e:
        return None, f"Connection error: {str(e)}"

def verify_token(token):
    """Verify JWT token with the auth service"""
    try:
        response = requests.post(
            f"{AUTH_SERVICE_API_BASE}/verify",
            json={"token": token},
            timeout=10
        )
        
        if response.status_code == 200:
            data = response.json()
            return data.get('success', False)
        return False
        
    except requests.exceptions.RequestException:
        return False

@app.route('/')
def index():
    """Home page"""
    return render_template('index.html')

@app.route('/login', methods=['GET', 'POST'])
def login():
    """Login page"""
    if request.method == 'POST':
        username = request.form.get('username')
        password = request.form.get('password')
        
        if not username or not password:
            flash('Please provide both username and password', 'error')
            return render_template('login.html')
        
        # Authenticate with auth service
        token, error = get_auth_token(username, password)
        
        if token:
            # Store token in session
            session['auth_token'] = token
            
            # Get user info from the login response
            if isinstance(token, dict) and 'user_state' in token:
                # If token is already a dict with user info (from login response)
                user = User(
                    user_id=token.get('user_id', 1),
                    username=username,
                    user_type=token.get('user_type', 'ADMIN'),
                    state=token.get('user_state', 'ACTIVE')
                )
            else:
                # Fallback to basic user info
                user = User(
                    user_id=1,
                    username=username,
                    user_type='ADMIN',
                    state='ACTIVE'
                )
            
            # Store user data in session
            session['user_data'] = {
                'id': user.id,
                'username': user.username,
                'user_type': user.user_type,
                'state': user.state
            }
            
            login_user(user)
            flash('Login successful!', 'success')
            return redirect(url_for('dashboard'))
        else:
            flash(f'Login failed: {error}', 'error')
    
    return render_template('login.html')

@app.route('/logout')
@login_required
def logout():
    """Logout user"""
    logout_user()
    session.clear()
    flash('You have been logged out', 'info')
    return redirect(url_for('index'))

@app.route('/dashboard')
@login_required
def dashboard():
    """Dashboard page - requires authentication"""
    return render_template('dashboard.html')

@app.route('/register', methods=['GET', 'POST'])
@login_required
def register():
    """Register new user - requires admin authentication"""
    if current_user.user_type != 'ADMIN':
        flash('Access denied. Admin privileges required.', 'error')
        return redirect(url_for('dashboard'))
    
    if request.method == 'POST':
        username = request.form.get('username')
        password = request.form.get('password')
        user_type = request.form.get('user_type')
        
        if not all([username, password, user_type]):
            flash('Please provide all required fields', 'error')
            return render_template('register.html')
        
        # Register user with auth service
        try:
            headers = {'Authorization': f'Bearer {session.get("auth_token")}'}
            response = requests.post(
                f"{AUTH_SERVICE_API_BASE}/register",
                json={
                    "username": username,
                    "password": password,
                    "userType": user_type
                },
                headers=headers,
                timeout=10
            )
            
            if response.status_code == 200:
                data = response.json()
                if data.get('success'):
                    flash('User registered successfully!', 'success')
                    return redirect(url_for('dashboard'))
                else:
                    flash(f'Registration failed: {data.get("message")}', 'error')
            else:
                flash(f'Registration failed: HTTP {response.status_code}', 'error')
                
        except requests.exceptions.RequestException as e:
            flash(f'Connection error: {str(e)}', 'error')
    
    return render_template('register.html')

@app.route('/change-password', methods=['GET', 'POST'])
@login_required
def change_password():
    """Change password - requires authentication"""
    if request.method == 'POST':
        current_password = request.form.get('current_password')
        new_password = request.form.get('new_password')
        
        if not current_password or not new_password:
            flash('Please provide both current and new password', 'error')
            return render_template('change_password.html')
        
        # Change password with auth service
        try:
            headers = {'Authorization': f'Bearer {session.get("auth_token")}'}
            response = requests.post(
                f"{AUTH_SERVICE_API_BASE}/change-password",
                json={
                    "currentPassword": current_password,
                    "newPassword": new_password
                },
                headers=headers,
                timeout=10
            )
            
            if response.status_code == 200:
                data = response.json()
                if data.get('success'):
                    flash('Password changed successfully!', 'success')
                    return redirect(url_for('dashboard'))
                else:
                    flash(f'Password change failed: {data.get("message")}', 'error')
            else:
                flash(f'Password change failed: HTTP {response.status_code}', 'error')
                
        except requests.exceptions.RequestException as e:
            flash(f'Connection error: {str(e)}', 'error')
    
    return render_template('change_password.html')

@app.route('/health')
def health():
    """Health check endpoint"""
    try:
        response = requests.get(f"{AUTH_SERVICE_API_BASE}/health", timeout=5)
        if response.status_code == 200:
            return {'status': 'healthy', 'auth_service': 'connected'}, 200
        else:
            return {'status': 'unhealthy', 'auth_service': 'error'}, 503
    except requests.exceptions.RequestException:
        return {'status': 'unhealthy', 'auth_service': 'unreachable'}, 503

# Error handlers
@app.errorhandler(404)
def not_found_error(error):
    return render_template('error.html', 
                         error_code="404",
                         error_title="Page Not Found",
                         error_message="The page you're looking for doesn't exist.",
                         troubleshooting="Please check the URL or navigate to a valid page.",
                         back_url="/",
                         back_text="Go Home"), 404

@app.errorhandler(500)
def internal_error(error):
    return render_template('error.html', 
                         error_code="500",
                         error_title="Internal Server Error",
                         error_message="Something went wrong on our end.",
                         troubleshooting="Please try again later or contact support if the problem continues.",
                         back_url="/",
                         back_text="Go Home"), 500

@app.errorhandler(403)
def forbidden_error(error):
    return render_template('error.html', 
                         error_code="403",
                         error_title="Access Forbidden",
                         error_message="You don't have permission to access this resource.",
                         troubleshooting="Please ensure you have the required role/permissions or contact your administrator.",
                         back_url="/login",
                         back_text="Back to Login"), 403

@app.errorhandler(401)
def unauthorized_error(error):
    return render_template('error.html', 
                         error_code="401",
                         error_title="Unauthorized",
                         error_message="You need to be authenticated to access this resource.",
                         troubleshooting="Please log in with valid credentials.",
                         back_url="/login",
                         back_text="Go to Login"), 401

if __name__ == '__main__':
    app.run(debug=True, host='0.0.0.0', port=5000)
