#!/bin/bash

echo "🚀 Building and deploying Spring Boot Auth Service..."

# Build the Spring Boot application
echo "📦 Building Spring Boot application..."
./mvnw clean package -DskipTests

if [ $? -eq 0 ]; then
    echo "✅ Build successful!"
else
    echo "❌ Build failed!"
    exit 1
fi

# Build Docker image
echo "🐳 Building Docker image..."
docker build -t auth-service:latest .

if [ $? -eq 0 ]; then
    echo "✅ Docker image built successfully!"
else
    echo "❌ Docker image build failed!"
    exit 1
fi

echo "🎉 Build complete!"
echo ""
echo "To start the services, run:"
echo "  docker-compose up -d"
echo ""
echo "To view logs, run:"
echo "  docker-compose logs -f"
echo ""
echo "To stop services, run:"
echo "  docker-compose down"
