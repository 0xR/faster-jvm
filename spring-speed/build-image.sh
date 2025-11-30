#!/bin/bash
set -e

echo "Building Spring Boot native image with Cloud Native Buildpacks..."
echo "This will use Paketo buildpacks to create a GraalVM native image"

# Use Spring Boot's buildpack integration for native images
# BP_NATIVE_IMAGE=true tells buildpack to use GraalVM native-image
./mvnw spring-boot:build-image \
  -DskipTests \
  -Dspring-boot.build-image.imageName=spring-speed:native \
  -Dspring-boot.build-image.builder=paketobuildpacks/builder-jammy-tiny \
  -Dspring-boot.build-image.env.BP_NATIVE_IMAGE=true

echo ""
echo "Image built successfully!"
echo "Run with: docker run -i --rm -p 8080:8080 -e SPRING_DATASOURCE_URL=jdbc:postgresql://host.docker.internal:5432/speedtest spring-speed:native"
