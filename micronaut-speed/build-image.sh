#!/bin/bash
set -e

echo "Building Micronaut native image with docker-native packaging..."
echo "This uses Micronaut's built-in Docker native image support"

# Use Micronaut's docker-native packaging which:
# - Builds the native image with GraalVM
# - Creates the Docker image automatically
# - No custom Dockerfile needed
# -Pgraalvm activates the GraalVM profile (required for native builds)
./mvnw package -Dpackaging=docker-native -Pgraalvm -DskipTests

echo ""
echo "Image built successfully!"
echo "Run with: ./run-image.sh"
