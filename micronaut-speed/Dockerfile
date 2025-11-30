####
# Multi-stage build for Micronaut Native Image
#
# Stage 1: Build native executable with GraalVM
# Stage 2: Create minimal runtime image
####

# Stage 1: Build
FROM ghcr.io/graalvm/native-image-community:25-ol9 AS builder

WORKDIR /build

# Copy maven wrapper and pom
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./

# Download dependencies (cached layer)
RUN ./mvnw dependency:go-offline

# Copy source code
COPY src/ src/

# Build native image using Micronaut's plugin
RUN ./mvnw package -Dpackaging=native-image

# Stage 2: Runtime
FROM registry.access.redhat.com/ubi9/ubi-minimal:9.6

WORKDIR /work/
RUN chown 1001 /work \
    && chmod "g+rwX" /work \
    && chown 1001:root /work

# Copy native executable from builder
COPY --from=builder --chown=1001:root --chmod=0755 /build/target/micronaut-speed /work/application

EXPOSE 8080
USER 1001

ENTRYPOINT ["./application"]
