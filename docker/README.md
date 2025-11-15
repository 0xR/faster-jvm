# PostgreSQL Docker Setup

This folder contains the Docker Compose configuration for running PostgreSQL for the faster-jvm projects.

## Quick Start

Start PostgreSQL:
```bash
cd docker
docker compose up -d
```

Stop PostgreSQL:
```bash
docker compose down
```

Stop and remove data:
```bash
docker compose down -v
```

## Database Connection Details

- **Host**: localhost
- **Port**: 5432
- **Database**: speedtest
- **Username**: devuser
- **Password**: devpassword
- **JDBC URL**: `jdbc:postgresql://localhost:5432/speedtest`

## Connection Strings for Each Framework

### Spring Boot (application.properties)
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/speedtest
spring.datasource.username=devuser
spring.datasource.password=devpassword
spring.datasource.driver-class-name=org.postgresql.Driver
```

### Quarkus (application.properties)
```properties
quarkus.datasource.db-kind=postgresql
quarkus.datasource.username=devuser
quarkus.datasource.password=devpassword
quarkus.datasource.jdbc.url=jdbc:postgresql://localhost:5432/speedtest
```

### Micronaut (application.yml)
```yaml
datasources:
  default:
    url: jdbc:postgresql://localhost:5432/speedtest
    username: devuser
    password: devpassword
    driverClassName: org.postgresql.Driver
```

### Ktor (application.conf)
```hocon
database {
    url = "jdbc:postgresql://localhost:5432/speedtest"
    user = "devuser"
    password = "devpassword"
    driver = "org.postgresql.Driver"
}
```

## Features

- PostgreSQL 16 (Alpine-based for smaller image size)
- Persistent data storage with named volume
- Health check configured
- Sample database initialization with `users` table
- Dedicated network for container isolation
