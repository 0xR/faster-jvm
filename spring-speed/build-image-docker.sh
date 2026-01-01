#!/bin/bash
set -e

echo "Building Spring Boot native image with Docker multi-stage build..."
echo "This uses GraalVM Native Image with Maven"

# Build the Docker image using multi-stage Dockerfile
docker build -t spring-speed:native .

echo ""
echo "Image built successfully!"
echo "Run with: ./run-image.sh"
