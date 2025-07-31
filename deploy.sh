#!/bin/bash
set -e

echo "Building Docker images for all services..."
docker-compose build

echo "Build complete." 