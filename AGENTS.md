# AGENTS.md

This file provides Context7 library IDs for AI agents working with this repository.

## Framework Documentation

Use these Context7-compatible library IDs to fetch up-to-date documentation for the frameworks used in this project:

### Spring Boot
- **Library ID**: `/spring-projects/spring-boot`
- **Project**: spring-speed/
- **Version**: 3.5.7
- **Description**: Spring Boot framework for rapid application development with production-ready features

### Quarkus
- **Library ID**: `/quarkusio/quarkus`
- **Project**: quarkus-speed/
- **Version**: 3.29.3
- **Description**: Supersonic Subatomic Java framework with native compilation support
- **Alternative**: `/websites/quarkus_io_guides` (comprehensive guides with 10,793 code snippets)

### Micronaut
- **Library ID**: `/micronaut-projects/micronaut-core`
- **Project**: micronaut-speed/
- **Version**: 4.10.2
- **Description**: Modern JVM framework with AOT compilation for microservices
- **Alternative**: `/websites/micronaut_io` (comprehensive documentation with 15,912 code snippets)

### Ktor
- **Library ID**: `/ktorio/ktor`
- **Project**: ktor-speed/
- **Version**: 3.3.2
- **Description**: Kotlin-native async web framework
- **Alternative**: `/websites/ktor_io` (comprehensive documentation with 1,376 code snippets)

## Usage

When using MCP Context7 tools, reference these library IDs:

```
mcp__context7__get-library-docs --context7CompatibleLibraryID "/quarkusio/quarkus" --topic "hibernate-orm-panache"
mcp__context7__get-library-docs --context7CompatibleLibraryID "/micronaut-projects/micronaut-core" --topic "data-jdbc"
mcp__context7__get-library-docs --context7CompatibleLibraryID "/ktorio/ktor" --topic "serialization"
```

## Additional Libraries

### Micronaut Data
- **Library ID**: `/micronaut-projects/micronaut-data`
- **Description**: Database access toolkit with AoT query compilation (used in micronaut-speed)

### Exposed ORM
- **Library ID**: Not available in Context7
- **Project**: ktor-speed/
- **Version**: 0.54.0
- **Note**: Used by Ktor project but not indexed in Context7
