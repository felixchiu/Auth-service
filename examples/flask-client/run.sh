#!/bin/bash

echo "🚀 Starting Flask Auth Client..."
echo "=================================="

# Check if Python is available
if ! command -v python3 &> /dev/null; then
    echo "❌ Python 3 is not installed or not in PATH"
    exit 1
fi

# Check if virtual environment exists
if [ ! -d "venv" ]; then
    echo "📦 Creating virtual environment..."
    python3 -m venv venv
fi

# Activate virtual environment
echo "🔧 Activating virtual environment..."
source venv/bin/activate

# Install dependencies
echo "📥 Installing dependencies..."
pip install -r requirements.txt

# Check if .env file exists
if [ ! -f ".env" ]; then
    echo "⚠️  .env file not found. Creating from template..."
    cp env.example .env
    echo "📝 Please edit .env file with your configuration before running"
fi

echo ""
echo "✅ Setup complete!"
echo "🌐 Flask app will start on http://localhost:5000"
echo "🔑 Make sure your Auth Service is running on http://localhost:8080"
echo ""
echo "Press Ctrl+C to stop the application"
echo ""

# Start the Flask application
python app.py
