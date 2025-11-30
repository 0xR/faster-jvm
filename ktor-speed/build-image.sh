#!/bin/bash
set -e

echo "Building Ktor JVM image..."
echo "Note: Ktor does not support native image compilation, building traditional JVM image"

# Build Docker image using multi-stage Dockerfile
docker build -t ktor-speed:jvm .

echo ""
echo "Image built successfully!"
echo "Run with: docker run -i --rm -p 8080:8080 ktor-speed:jvm"
