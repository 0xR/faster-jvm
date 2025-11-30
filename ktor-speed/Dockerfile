####
# Multi-stage build for Ktor JVM application
#
# Stage 1: Build fat JAR with Maven
# Stage 2: Create runtime image with JRE
####

# Stage 1: Build
FROM maven:3.9-eclipse-temurin-21 AS builder

WORKDIR /build

# Copy maven files
COPY pom.xml ./

# Download dependencies (cached layer)
RUN mvn dependency:go-offline

# Copy source code
COPY src/ src/

# Build fat JAR
RUN mvn package

# Stage 2: Runtime
FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

# Copy fat JAR from builder
COPY --from=builder /build/target/ktor-speed-0.0.1-jar-with-dependencies.jar /app/application.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "/app/application.jar"]
