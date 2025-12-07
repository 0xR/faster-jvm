#!/bin/bash
set -e

echo "Building Ktor GraalVM Native Image..."
echo "This will create a native executable using GraalVM (requires CIO engine)"

# Build Docker image using multi-stage Dockerfile
docker build -t ktor-speed:native .

echo ""
echo "Native image built successfully!"
echo "Run with: ./run-image.sh"
