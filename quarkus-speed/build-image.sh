#!/bin/bash
set -e

echo "Building Quarkus native executable..."
./mvnw package -Dnative -Dquarkus.native.container-build=true

echo "Building Docker image..."
docker build -f src/main/docker/Dockerfile.native-micro -t quarkus-speed:native .

echo "Image built successfully!"
echo "Run with: docker run -i --rm -p 8080:8080 quarkus-speed:native"
