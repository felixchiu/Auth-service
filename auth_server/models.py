from datetime import datetime, timezone
from auth_server import db

class User(db.Model):
    __tablename__ = 'users'
    id = db.Column(db.Integer, primary_key=True)
    username = db.Column(db.String(80), unique=True, nullable=False)
    password_hash = db.Column(db.String(128), nullable=False)
    created_at = db.Column(db.DateTime, default=lambda: datetime.now(timezone.utc))
    
    # User state management
    state = db.Column(db.String(20), default='inactive')  # active, inactive, locked, hold
    login_attempts = db.Column(db.Integer, default=0)
    last_login_attempt = db.Column(db.DateTime)
    
    # User type management
    user_type = db.Column(db.String(20), default='user')  # admin, user
    
    def is_active(self):
        return self.state == 'active'
    
    def is_locked(self):
        return self.state == 'locked'
    
    def is_admin(self):
        return self.user_type == 'admin'
    
    def can_access_ui(self):
        return self.is_admin()
    
    def increment_login_attempts(self):
        self.login_attempts += 1
        self.last_login_attempt = datetime.now(timezone.utc)
        if self.login_attempts >= 3:
            self.state = 'locked'
        db.session.commit()
    
    def reset_login_attempts(self):
        self.login_attempts = 0
        self.last_login_attempt = None
        db.session.commit()
    
    def unlock_account(self):
        self.state = 'active'
        self.login_attempts = 0
        self.last_login_attempt = None
        db.session.commit()
    
    def activate_account(self):
        self.state = 'active'
        db.session.commit()
