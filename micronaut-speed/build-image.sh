#!/bin/bash
set -e

echo "Building Micronaut native image with GraalVM..."

# Build Docker image using multi-stage Dockerfile
docker build -t micronaut-speed:native .

echo ""
echo "Image built successfully!"
echo "Run with: ./run-image.sh"
