# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

This is a JVM framework performance comparison project featuring four separate applications built with different frameworks:
- **Spring Boot** (spring-speed): Traditional enterprise Java framework
- **Quarkus** (quarkus-speed): Supersonic Subatomic Java Framework with native compilation support
- **Micronaut** (micronaut-speed): Cloud-native microservices framework with AOT compilation
- **Ktor** (ktor-speed): Kotlin-native async web framework

Each project is a standalone Maven-based application that connects to a shared PostgreSQL database for testing purposes.

## Project Structure

```
faster-jvm/
├── spring-speed/        # Spring Boot 3.5.7 (Java 25)
├── quarkus-speed/       # Quarkus 3.29.3 (Java 21)
├── micronaut-speed/     # Micronaut 4.10.2 (Java 25)
├── ktor-speed/          # Ktor 3.3.2 (Kotlin 2.2.20)
└── docker/              # PostgreSQL Docker setup
```

## Java Version Management

The project uses asdf for Java version management:
- Project configured for Java 25 (OpenJDK 25.0.1)
- Note: Quarkus is currently configured for Java 21 in its pom.xml

## Database Setup

All projects share a PostgreSQL database for testing. Start it before running any application:

```bash
cd docker
docker compose up -d
```

Database connection details:
- Host: localhost:5432
- Database: speedtest
- Username: devuser
- Password: devpassword
- JDBC URL: `jdbc:postgresql://localhost:5432/speedtest`

Stop and clean up:
```bash
cd docker
docker compose down -v  # -v removes data volumes
```

## Building and Running Projects

All projects use Maven. Commands must be run from within each project directory.

### Continuous Testing

All four frameworks support continuous testing (automatically re-running tests when files change):

- **Quarkus**: Built-in continuous testing (`./mvnw quarkus:dev` then press 'r')
- **Spring Boot, Micronaut, Ktor**: Use fizzed-watcher-maven-plugin (`./mvnw fizzed-watcher:run` or
  `mvn fizzed-watcher:run`)

This feature is ideal for test-driven development (TDD) workflows.

### Spring Boot (spring-speed/)

```bash
# Run in dev mode
./mvnw spring-boot:run

# Build
./mvnw package

# Run packaged application
java -jar target/spring-speed-0.0.1-SNAPSHOT.jar

# Run tests
./mvnw test

# Run tests continuously (auto re-run on file changes)
./mvnw fizzed-watcher:run
```

### Quarkus (quarkus-speed/)

```bash
# Run in dev mode (with live coding)
./mvnw quarkus:dev
# Dev UI available at http://localhost:8080/q/dev/

# Build JVM mode
./mvnw package

# Run packaged application
java -jar target/quarkus-app/quarkus-run.jar

# Build uber-jar
./mvnw package -Dquarkus.package.jar.type=uber-jar

# Build native executable (requires GraalVM)
./mvnw package -Dnative

# Build native in container (no local GraalVM needed)
./mvnw package -Dnative -Dquarkus.native.container-build=true

# Run native executable
./target/quarkus-speed-1.0.0-SNAPSHOT-runner

# Run tests
./mvnw test

# Run tests continuously (built-in with Quarkus)
./mvnw quarkus:dev
# Then press 'r' to enable continuous testing
# Or use: ./mvnw quarkus:test
```

### Micronaut (micronaut-speed/)

```bash
# Run application
./mvnw mn:run

# Build
./mvnw package

# Run packaged application
java -jar target/micronaut-speed-0.1.jar

# Run tests
./mvnw test

# Run tests continuously (auto re-run on file changes)
./mvnw fizzed-watcher:run
```

Key Micronaut features:
- Uses Micronaut Data JDBC for database access
- AOT compilation support (currently disabled: `micronaut.aot.enabled=false`)
- Main class: `com.example.Application`

### Ktor (ktor-speed/)

```bash
# Build
mvn package

# Run server
java -jar target/ktor-speed-0.0.1-jar-with-dependencies.jar

# Run tests
mvn test

# Run tests continuously (auto re-run on file changes)
mvn fizzed-watcher:run
```

Server starts at http://0.0.0.0:8080 when successful.

## Architecture Notes

### Package Structure
- **Spring**: `com.example.spring_speed` (note: uses underscore due to Maven naming constraints)
- **Quarkus**: `org.acme`
- **Micronaut**: `com.example`
- **Ktor**: Kotlin files directly in `src/main/kotlin/`

### Ktor Application Structure
Ktor uses a modular plugin-based architecture with separate files:
- `Application.kt`: Main entry point
- `Routing.kt`: Route definitions
- `Serialization.kt`: Content negotiation setup
- `Databases.kt`: Database connection configuration
- `CitySchema.kt`: Database schema and entities

### Database Access Patterns
- **Spring**: Spring Data JDBC with REST repositories
- **Quarkus**: Hibernate ORM with Panache (active record pattern)
- **Micronaut**: Micronaut Data JDBC
- **Ktor**: Direct JDBC with Exposed ORM or Ktorm

### Testing Considerations

- Each framework has H2 database dependencies for testing alongside PostgreSQL drivers
- Tests can run without the Docker PostgreSQL instance
- All frameworks support continuous testing for TDD workflows:
  - **Quarkus**: Native support via `quarkus:dev` mode
  - **Spring Boot/Micronaut/Ktor**: Via fizzed-watcher-maven-plugin

## Development Workflow

When working across multiple projects:
1. Start the shared PostgreSQL database first (`cd docker && docker compose up -d`)
2. Each application runs on its default port (check individual framework docs)
3. Use framework-specific dev modes for hot reload during development
4. Remember to run commands from within the correct project directory

## Performance Testing Context

This repository exists to compare startup time, memory usage, and runtime performance across frameworks. When making changes:
- Keep implementations equivalent across frameworks
- Document any framework-specific optimizations
- Be mindful of dependencies that might affect startup time or memory footprint
