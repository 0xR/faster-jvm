####
# Multi-stage build for Ktor GraalVM Native Image
#
# Stage 1: Build fat JAR with Maven
# Stage 2: Build native image with GraalVM
# Stage 3: Create minimal runtime image
####

# Stage 1: Build fat JAR
FROM maven:3.9-eclipse-temurin-21 AS builder

WORKDIR /build

# Copy maven files
COPY pom.xml ./

# Download dependencies (cached layer)
RUN mvn dependency:go-offline

# Copy source code
COPY src/ src/

# Build fat JAR (required for native-image tool)
RUN mvn package -DskipTests

# Stage 2: Build native image with GraalVM
FROM ghcr.io/graalvm/native-image-community:21 AS graalvm

WORKDIR /app

# Copy the fat JAR from builder
COPY --from=builder /build/target/ktor-speed-0.0.1-jar-with-dependencies.jar ./app.jar

# Copy reflection and resource configuration for GraalVM
COPY --from=builder /build/src/main/resources/META-INF/native-image /app/META-INF/native-image

# Build native image
RUN native-image \
    --no-fallback \
    --enable-http \
    --enable-https \
    -H:ReflectionConfigurationFiles=/app/META-INF/native-image/reflect-config.json \
    -H:ResourceConfigurationFiles=/app/META-INF/native-image/resource-config.json \
    -H:+ReportExceptionStackTraces \
    --initialize-at-build-time=org.slf4j.LoggerFactory,org.slf4j.impl.StaticLoggerBinder,ch.qos.logback \
    -jar app.jar \
    ktor-speed-native

# Stage 3: Runtime
FROM debian:bookworm-slim AS runtime

# Install required runtime libraries
RUN apt-get update && \
    apt-get install -y --no-install-recommends \
    libz1 \
    && rm -rf /var/lib/apt/lists/*

WORKDIR /app

# Copy the native executable
COPY --from=graalvm /app/ktor-speed-native /app/ktor-speed-native

# Copy application resources
COPY --from=builder /build/src/main/resources/application.yaml /app/application.yaml
COPY --from=builder /build/src/main/resources/logback.xml /app/logback.xml

EXPOSE 8080

ENTRYPOINT ["/app/ktor-speed-native"]
