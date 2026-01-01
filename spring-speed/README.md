# Spring Boot Speed Test - Native Image

This is a Spring Boot 3.5.7 application configured for GraalVM Native Image compilation, demonstrating optimal startup time and memory footprint.

## Features

- **Spring Boot 3.5.7** with native image support
- **Spring Data JPA** with Hibernate
- **Spring Data REST** for automatic REST API generation
- **PostgreSQL** database support
- **GraalVM Native Image** compilation for fast startup and low memory usage

## Prerequisites

- Java 25 (GraalVM recommended for local native builds)
- Docker (for containerized builds)
- PostgreSQL database (via docker-compose)

## Native Image Configuration

The application uses Spring Boot's idiomatic approach to native image compilation:

1. **Maven Configuration** (`pom.xml`):
   - Parent: `spring-boot-starter-parent` 3.5.7 (provides `native` profile)
   - Plugin: `native-maven-plugin` for GraalVM Native Image compilation
   - All Spring Boot components have automatic native image hints

2. **Build Profiles**:
   - `native` - Activates AOT processing and native compilation
   - `nativeTest` - Runs tests in native mode

## Building

### Option 1: Cloud Native Buildpacks (Recommended)

Uses Paketo buildpacks for a complete containerized build:

```bash
./build-image.sh
```

This uses `spring-boot:build-image` with native image buildpack support.

### Option 2: Docker Multi-Stage Build

Uses GraalVM container for native compilation:

```bash
./build-image-docker.sh
```

This uses the `Dockerfile` with multi-stage build.

### Option 3: Local Native Build

Build native executable locally (requires GraalVM):

```bash
./mvnw -Pnative native:compile
```

The native executable will be in `target/spring-speed`.

## Running

### With Docker

```bash
./run-image.sh
```

### Local Native Executable

```bash
./target/spring-speed
```

Make sure PostgreSQL is running and configured in `application.yaml`.

## Testing

### Regular JVM Tests

```bash
./mvnw test
```

### Native Tests

Run tests in native mode:

```bash
./mvnw -PnativeTest test
```

## API Endpoints

- `GET /api/users` - List all users
- `GET /api/users/{id}` - Get user by ID
- `POST /api/users` - Create new user
- `PUT /api/users/{id}/email` - Update user email
- `DELETE /api/users/{id}` - Delete user
- `GET /api/health` - Health check
- `GET /api/stats` - User statistics

## Native Image Benefits

- **Fast Startup**: ~0.1-0.2 seconds (vs 2-3 seconds JVM)
- **Low Memory**: ~50-100 MB (vs 200-400 MB JVM)
- **Small Image**: ~150-200 MB (vs 300-500 MB JVM)
- **Instant Scale**: Ideal for serverless and Kubernetes

## Configuration

Database configuration in `src/main/resources/application.yaml`:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/speedtest
    username: devuser
    password: devpassword
```

## Spring Boot Native Image Features

Spring Boot 3+ provides excellent native image support with:

- Automatic reflection hints for Spring components
- JPA/Hibernate entity metadata at build time
- Serialization hints for Jackson/JSON
- Resource bundling for configuration files
- Proxy configuration for Spring AOP

All configured automatically through AOT processing.
