#!/bin/bash
set -e

echo "Running Ktor GraalVM Native Image Docker container..."
docker run -i --rm -p 8080:8080 --network docker_faster-jvm-network \
  -e POSTGRES_URL=jdbc:postgresql://faster-jvm-postgres:5432/ktorspeedtest \
  -e POSTGRES_USER=devuser \
  -e POSTGRES_PASSWORD=devpassword \
  ktor-speed:native
