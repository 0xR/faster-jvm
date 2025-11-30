#!/bin/bash
set -e

echo "Building Micronaut native image with GraalVM..."

# Build Docker image using multi-stage Dockerfile
docker build -t micronaut-speed:native .

echo ""
echo "Image built successfully!"
echo "Run with: docker run -i --rm -p 8080:8080 -e DATASOURCES_DEFAULT_URL=jdbc:postgresql://host.docker.internal:5432/speedtest micronaut-speed:native"
