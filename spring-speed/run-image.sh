#!/bin/bash
set -e

echo "Running Spring Boot native Docker image..."
docker run -i --rm -p 8080:8080 --network docker_faster-jvm-network -e SPRING_DATASOURCE_URL=jdbc:postgresql://faster-jvm-postgres:5432/speedtest spring-speed:native
