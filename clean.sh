#!/bin/bash

echo "🧹 Cleaning up Docker containers and images for auth_service..."

# Stop and remove containers
echo "📦 Stopping and removing containers..."
docker-compose down --volumes --remove-orphans

# Remove containers with auth_service in the name
echo "🗑️  Removing auth_service containers..."
docker ps -a --filter "name=auth_service" --format "{{.ID}}" | xargs -r docker rm -f

# Remove images with auth_service in the name
echo "🖼️  Removing auth_service images..."
docker images --filter "reference=*auth_service*" --format "{{.ID}}" | xargs -r docker rmi -f

# Remove any dangling images (unused images)
echo "🧽 Removing dangling images..."
docker image prune -f

# Remove any unused volumes
echo "💾 Removing unused volumes..."
docker volume prune -f

# Remove any unused networks
echo "🌐 Removing unused networks..."
docker network prune -f

echo "✅ Cleanup complete! All auth_service containers and images have been removed."
echo ""
echo "To rebuild and start fresh:"
echo "  ./deploy.sh  # Build images"
echo "  ./run.sh     # Start services" 