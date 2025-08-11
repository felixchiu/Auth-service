#!/bin/bash

echo "🚀 Starting Spring Boot Auth Service..."

# Check if Docker is running
if ! docker info > /dev/null 2>&1; then
    echo "❌ Docker is not running. Please start Docker first."
    exit 1
fi

# Start the services
echo "🐳 Starting services with Docker Compose..."
docker-compose up -d

if [ $? -eq 0 ]; then
    echo "✅ Services started successfully!"
    echo ""
    echo "🌐 Application URLs:"
    echo "  - Web UI: http://localhost:8080"
    echo "  - Health Check: http://localhost:8080/api/health"
    echo "  - API Base: http://localhost:8080/api"
    echo ""
    echo "📊 To view logs:"
    echo "  docker-compose logs -f"
    echo ""
    echo "🛑 To stop services:"
    echo "  docker-compose down"
    echo ""
    echo "🔑 Default Admin Credentials:"
    echo "  - Username: admin@auth.local"
    echo "  - Password: AdminSecurePass123!"
else
    echo "❌ Failed to start services!"
    exit 1
fi
