#!/bin/bash
set -e

echo "Running Quarkus native Docker image..."
docker run -i --rm -p 8080:8080 --network docker_faster-jvm-network -e DB_HOST=faster-jvm-postgres quarkus-speed:native
