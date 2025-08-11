#!/bin/bash

echo "🧹 Cleaning up Spring Boot Auth Service..."

# Stop and remove containers
echo "🐳 Stopping and removing containers..."
docker-compose down

# Remove Docker images
echo "🗑️ Removing Docker images..."
docker rmi auth-service:latest 2>/dev/null || true

# Remove Maven target directory
echo "📁 Removing Maven build artifacts..."
rm -rf target/

# Remove any dangling Docker resources
echo "🧽 Cleaning up Docker resources..."
docker system prune -f

echo "✅ Cleanup complete!"
echo ""
echo "To rebuild and start fresh:"
echo "  ./deploy.sh"
echo "  ./run.sh"
