import os
from flask import Flask, request, jsonify, render_template, redirect, url_for, session, flash
from dotenv import load_dotenv
from datetime import datetime, timedelta, timezone
import jwt
from passlib.hash import bcrypt
from functools import wraps
from sqlalchemy import text

from auth_server import db
from auth_server.models import User

load_dotenv()

app = Flask(__name__)
app.config['SQLALCHEMY_DATABASE_URI'] = os.getenv('DATABASE_URL', 'sqlite:///db.sqlite3')
app.config['SQLALCHEMY_TRACK_MODIFICATIONS'] = False
app.config['SECRET_KEY'] = os.getenv('SECRET_KEY', 'supersecret')
app.config['PERMANENT_SESSION_LIFETIME'] = timedelta(hours=8)  # 8 hour session timeout
db.init_app(app)

# Session timeout middleware
@app.before_request
def check_session_timeout():
    """Check if session has expired and clear if necessary"""
    # Skip session check for health endpoint
    if request.endpoint == 'health':
        return
    
    if 'username' in session:
        try:
            # Check if session is still valid
            user = User.query.get(session.get('user_id'))
            if not user or not user.is_active():
                session.clear()
                flash('Session expired. Please log in again.', 'warning')
                return redirect(url_for('login'))
        except Exception as e:
            # Handle database errors gracefully
            session.clear()
            flash('Database connection error. Please try again.', 'danger')
            return redirect(url_for('login'))

# Initialize database tables
def init_db():
    with app.app_context():
        try:
            db.create_all()
            # Create default admin user if none exists
            admin_user = User.query.filter_by(user_type='admin').first()
            if not admin_user:
                admin_user = User(
                    username='admin@auth.local',
                    password_hash=bcrypt.hash('AdminSecurePass123!'),
                    user_type='admin',
                    state='active'
                )
                db.session.add(admin_user)
                db.session.commit()
                print("Default admin user created: admin@auth.local / AdminSecurePass123!")
            print("Database tables created successfully")
        except Exception as e:
            print(f"Error creating database tables: {e}")

@app.route('/init-db')
def init_database():
    """Manual route to initialize database tables and admin user"""
    try:
        with app.app_context():
            init_db()  # This will create tables AND admin user
            return jsonify({'message': 'Database tables and admin user created successfully'})
    except Exception as e:
        return jsonify({'error': str(e)}), 500

def admin_required(f):
    @wraps(f)
    def decorated(*args, **kwargs):
        if 'user_id' not in session:
            flash('Please log in to access this page.', 'warning')
            return redirect(url_for('login'))
        
        user = User.query.get(session['user_id'])
        if not user:
            session.clear()
            flash('Session expired. Please log in again.', 'warning')
            return redirect(url_for('login'))
        
        if not user.is_active():
            session.clear()
            flash('Your account is not active. Please contact an administrator.', 'danger')
            return redirect(url_for('login'))
        
        if not user.is_admin():
            flash('Access denied. Admin privileges required.', 'danger')
            return redirect(url_for('login'))
        
        return f(*args, **kwargs)
    return decorated

# --- UI Flows (Admin Only) ---
@app.route('/register', methods=['GET', 'POST'])
@admin_required
def register():
    if request.method == 'POST':
        username = request.form['username']
        password = request.form['password']
        user_type = request.form.get('user_type', 'user')
        if not username or not password:
            flash('Missing username or password', 'danger')
            return render_template('register.html')
        try:
            if User.query.filter_by(username=username).first():
                flash('User already exists', 'danger')
                return render_template('register.html')
            password_hash = bcrypt.hash(password)
            user = User(username=username, password_hash=password_hash, state='inactive', user_type=user_type)
            db.session.add(user)
            db.session.commit()
            flash('User registered successfully. Account needs activation.', 'success')
            return redirect(url_for('admin_users'))
        except Exception as e:
            db.session.rollback()
            flash(f'Registration failed: {str(e)}', 'danger')
            return render_template('register.html')
    return render_template('register.html')

@app.route('/login', methods=['GET', 'POST'])
def login():
    # Redirect if already logged in
    if 'username' in session:
        user = User.query.get(session.get('user_id'))
        if user:
            if user.is_admin():
                return redirect(url_for('admin_users'))
            else:
                return redirect(url_for('api_info'))
    
    if request.method == 'POST':
        username = request.form['username']
        password = request.form['password']
        try:
            user = User.query.filter_by(username=username).first()
            if not user:
                flash('Invalid credentials', 'danger')
                return render_template('login.html')
            
            # Check if account is locked
            if user.is_locked():
                flash('Account is locked due to multiple failed login attempts. Please unlock your account.', 'danger')
                return render_template('login.html')
            
            # Check if account is inactive
            if not user.is_active():
                flash('Account is not active. Please activate your account first.', 'danger')
                return render_template('login.html')
            
            if not bcrypt.verify(password, user.password_hash):
                user.increment_login_attempts()
                flash('Invalid credentials', 'danger')
                return render_template('login.html')
            
            # Successful login - reset attempts
            user.reset_login_attempts()
            session.permanent = True  # Enable session timeout
            session['username'] = username
            session['user_id'] = user.id
            session['user_type'] = user.user_type
            
            # Redirect based on user type
            if user.is_admin():
                return redirect(url_for('admin_users'))
            else:
                flash('API access only. Use JWT tokens for authentication.', 'info')
                return redirect(url_for('api_info'))
        except Exception as e:
            flash(f'Login failed: {str(e)}', 'danger')
            return render_template('login.html')
    return render_template('login.html')

@app.route('/logout')
def logout():
    session.clear()
    return redirect(url_for('login'))

@app.route('/activate', methods=['GET', 'POST'])
@admin_required
def activate_account():
    if request.method == 'POST':
        username = request.form['username']
        user = User.query.filter_by(username=username).first()
        if user and user.state == 'inactive':
            user.activate_account()
            flash('Account activated successfully.', 'success')
            return redirect(url_for('admin_users'))
        else:
            flash('Invalid username or account already active.', 'danger')
    return render_template('activate.html')

@app.route('/unlock', methods=['GET', 'POST'])
@admin_required
def unlock_account():
    if request.method == 'POST':
        username = request.form['username']
        user = User.query.filter_by(username=username).first()
        if user and user.is_locked():
            user.unlock_account()
            flash('Account unlocked successfully.', 'success')
            return redirect(url_for('admin_users'))
        else:
            flash('Invalid username or account not locked.', 'danger')
    return render_template('unlock.html')

def login_required(f):
    @wraps(f)
    def decorated(*args, **kwargs):
        if 'username' not in session:
            flash('Please log in to access this page.', 'warning')
            return redirect(url_for('login'))
        
        # Check if user still exists and is active
        user = User.query.get(session.get('user_id'))
        if not user:
            session.clear()
            flash('Session expired. Please log in again.', 'warning')
            return redirect(url_for('login'))
        
        if not user.is_active():
            session.clear()
            flash('Your account is not active. Please contact an administrator.', 'danger')
            return redirect(url_for('login'))
        
        return f(*args, **kwargs)
    return decorated

@app.route('/admin/users')
@admin_required
def admin_users():
    try:
        users = User.query.all()
        return render_template('users.html', users=users, username=session.get('username'))
    except Exception as e:
        flash(f'Failed to load users: {str(e)}', 'danger')
        return redirect(url_for('login'))

@app.route('/admin/delete-user/<int:user_id>', methods=['POST'])
@admin_required
def delete_user(user_id):
    try:
        user = User.query.get(user_id)
        if user and user.id != session['user_id']:  # Prevent self-deletion
            db.session.delete(user)
            db.session.commit()
            flash('User deleted successfully.', 'success')
        else:
            flash('Cannot delete user.', 'danger')
    except Exception as e:
        flash(f'Failed to delete user: {str(e)}', 'danger')
    return redirect(url_for('admin_users'))

@app.route('/health')
def health():
    """Health check endpoint - no authentication required"""
    try:
        # Check database connection with a simple query
        db.session.execute(text('SELECT 1'))
        
        # Check if tables exist by trying to query the users table
        try:
            db.session.execute(text('SELECT COUNT(*) FROM users'))
            tables_status = 'tables_exist'
        except Exception as table_error:
            tables_status = 'tables_missing'
            # Don't fail the health check for missing tables, just report it
        
        return jsonify({
            'status': 'healthy',
            'timestamp': datetime.now(timezone.utc).isoformat(),
            'service': 'auth_server',
            'database': 'connected',
            'tables': tables_status
        }), 200
    except Exception as e:
        return jsonify({
            'status': 'unhealthy',
            'timestamp': datetime.now(timezone.utc).isoformat(),
            'service': 'auth_server',
            'database': 'disconnected',
            'error': str(e)
        }), 503

@app.route('/')
def root():
    """Root route - redirect to login"""
    return redirect(url_for('login'))

@app.route('/api-info')
@login_required
def api_info():
    return render_template('api_info.html')

# --- API Endpoints (for all authenticated users) ---
@app.route('/api/register', methods=['POST'])
def api_register():
    data = request.get_json()
    username = data.get('username')
    password = data.get('password')
    user_type = data.get('user_type', 'user')
    if not username or not password:
        return jsonify({'error': 'Missing username or password'}), 400
    try:
        if User.query.filter_by(username=username).first():
            return jsonify({'error': 'User already exists'}), 409
        password_hash = bcrypt.hash(password)
        user = User(username=username, password_hash=password_hash, state='inactive', user_type=user_type)
        db.session.add(user)
        db.session.commit()
        return jsonify({'message': 'User registered. Account needs activation.'}), 201
    except Exception as e:
        db.session.rollback()
        return jsonify({'error': str(e)}), 500

@app.route('/api/login', methods=['POST'])
def api_login():
    data = request.get_json()
    username = data.get('username')
    password = data.get('password')
    try:
        user = User.query.filter_by(username=username).first()
        if not user:
            return jsonify({'error': 'Invalid credentials'}), 401
        
        if user.is_locked():
            return jsonify({'error': 'Account is locked due to multiple failed login attempts'}), 423
        
        if not user.is_active():
            return jsonify({'error': 'Account is not active'}), 423
        
        if not bcrypt.verify(password, user.password_hash):
            user.increment_login_attempts()
            return jsonify({'error': 'Invalid credentials'}), 401
        
        # Successful login
        user.reset_login_attempts()
        payload = {
            'sub': user.username,
            'user_type': user.user_type,
            'exp': datetime.utcnow() + timedelta(hours=1)
        }
        token = jwt.encode(payload, app.config['SECRET_KEY'], algorithm='HS256')
        return jsonify({'access_token': token, 'user_type': user.user_type})
    except Exception as e:
        return jsonify({'error': str(e)}), 500

@app.route('/api/activate', methods=['POST'])
def api_activate():
    data = request.get_json()
    username = data.get('username')
    try:
        user = User.query.filter_by(username=username).first()
        if user and user.state == 'inactive':
            user.activate_account()
            return jsonify({'message': 'Account activated successfully'})
        else:
            return jsonify({'error': 'Invalid username or account already active'}), 400
    except Exception as e:
        return jsonify({'error': str(e)}), 500

@app.route('/api/unlock', methods=['POST'])
def api_unlock():
    data = request.get_json()
    username = data.get('username')
    try:
        user = User.query.filter_by(username=username).first()
        if user and user.is_locked():
            user.unlock_account()
            return jsonify({'message': 'Account unlocked successfully'})
        else:
            return jsonify({'error': 'Invalid username or account not locked'}), 400
    except Exception as e:
        return jsonify({'error': str(e)}), 500

@app.route('/api/verify', methods=['POST'])
def api_verify():
    data = request.get_json()
    token = data.get('token')
    try:
        payload = jwt.decode(token, app.config['SECRET_KEY'], algorithms=['HS256'])
        return jsonify(payload)
    except jwt.ExpiredSignatureError:
        return jsonify({'error': 'Token expired'}), 401
    except jwt.InvalidTokenError:
        return jsonify({'error': 'Invalid token'}), 401

@app.route('/api/users', methods=['GET'])
def api_list_users():
    # JWT-protected API endpoint
    token = None
    if 'Authorization' in request.headers:
        auth_header = request.headers['Authorization']
        if auth_header.startswith('Bearer '):
            token = auth_header.split(' ')[1]
    if not token:
        return jsonify({'error': 'Token is missing!'}), 401
    try:
        payload = jwt.decode(token, app.config['SECRET_KEY'], algorithms=['HS256'])
        # Check if user is admin
        user = User.query.filter_by(username=payload['sub']).first()
        if not user or not user.is_admin():
            return jsonify({'error': 'Admin access required'}), 403
    except jwt.ExpiredSignatureError:
        return jsonify({'error': 'Token expired'}), 401
    except jwt.InvalidTokenError:
        return jsonify({'error': 'Invalid token'}), 401
    try:
        users = User.query.all()
        return jsonify([{
            'id': u.id, 
            'username': u.username, 
            'created_at': u.created_at,
            'state': u.state,
            'login_attempts': u.login_attempts,
            'user_type': u.user_type
        } for u in users])
    except Exception as e:
        return jsonify({'error': str(e)}), 500

@app.errorhandler(404)
def not_found(error):
    """Handle 404 errors - redirect to login"""
    flash('Page not found.', 'warning')
    return redirect(url_for('login'))

if __name__ == '__main__':
    # Initialize database on startup
    with app.app_context():
        init_db()
    app.run(host='0.0.0.0', port=5000)
