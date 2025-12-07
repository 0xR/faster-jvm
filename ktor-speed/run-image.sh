#!/bin/bash
set -e

echo "Running Ktor JVM Docker image..."
docker run -i --rm -p 8080:8080 --network docker_faster-jvm-network -e DB_HOST=faster-jvm-postgres ktor-speed:jvm
