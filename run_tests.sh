#!/bin/bash

echo "🧪 Authentication Test Automation Runner"
echo "========================================"

# Check if Python is installed
if ! command -v python3 &> /dev/null; then
    echo "❌ Python 3 is not installed. Please install Python 3.8+ first."
    exit 1
fi

# Check if pip is installed
if ! command -v pip3 &> /dev/null; then
    echo "❌ pip3 is not installed. Please install pip3 first."
    exit 1
fi

echo "✅ Python 3 and pip3 found"

# Install dependencies
echo "📦 Installing Python dependencies..."
pip3 install -r requirements.txt

if [ $? -ne 0 ]; then
    echo "❌ Failed to install dependencies"
    exit 1
fi

echo "✅ Dependencies installed"

# Check if Chrome is installed
if ! command -v google-chrome &> /dev/null && ! command -v chromium-browser &> /dev/null && ! command -v chrome &> /dev/null; then
    echo "⚠️  Chrome/Chromium not found. The tests will try to use the system's default browser."
    echo "   If you encounter issues, please install Chrome or Chromium."
else
    echo "✅ Chrome/Chromium found"
fi

# Check if the application is running
echo "🔍 Checking if the application is running..."
if curl -s http://localhost:8080/api/health > /dev/null; then
    echo "✅ Application is running on localhost:8080"
else
    echo "❌ Application is not running on localhost:8080"
    echo "   Please start the Spring Boot application first with: mvn spring-boot:run"
    exit 1
fi

# Run the tests
echo "🚀 Running authentication tests..."
python3 test_auth.py

# Exit with the test result
exit $?
