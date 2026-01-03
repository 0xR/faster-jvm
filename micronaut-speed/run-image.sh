#!/bin/bash
set -e

echo "Running Micronaut native Docker image..."
docker run -i --rm -p 8080:8080 --network docker_faster-jvm-network \
  -e DATASOURCES_DEFAULT_URL=jdbc:postgresql://faster-jvm-postgres:5432/speedtest \
  -e DATASOURCES_DEFAULT_USERNAME=devuser \
  -e DATASOURCES_DEFAULT_PASSWORD=devpassword \
  micronaut-speed:latest
