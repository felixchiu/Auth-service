#!/bin/bash

echo "🚀 Starting Auth Server..."

# Wait for MySQL to be ready
echo "⏳ Waiting for MySQL to be ready..."
while ! mysqladmin ping -h"mysql" -P"3306" --silent; do
    sleep 1
done
echo "✅ MySQL is ready!"

# Initialize database
echo "🗄️  Initializing database..."
curl -s http://localhost:5000/init-db > /dev/null
echo "✅ Database initialized!"

# Start Flask app
echo "🌐 Starting Flask application..."
flask run --host=0.0.0.0 --port=5000 