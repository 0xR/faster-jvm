# Micronaut Speed Test - Native Image

This project demonstrates Micronaut's native image capabilities with GraalVM.

## Building

### Docker Native Image (Recommended)

Micronaut provides built-in support for creating Docker images with native executables using `-Dpackaging=docker-native`:

```bash
./build-image.sh
```

This command:
- Compiles the application to a GraalVM native executable inside Docker
- Creates an optimized Docker image automatically
- Uses `ghcr.io/graalvm/native-image-community:21-ol9` as the build image
- Produces a minimal runtime image (~166MB)

No custom Dockerfile is needed - Micronaut handles everything!

### Running

Start the database first:
```bash
cd ../docker && docker-compose up -d
```

Then run the image:
```bash
./run-image.sh
```

The application will start in milliseconds and listen on port 8080.

---

## Micronaut 4.10.2 Documentation

- [User Guide](https://docs.micronaut.io/4.10.2/guide/index.html)
- [API Reference](https://docs.micronaut.io/4.10.2/api/index.html)
- [Configuration Reference](https://docs.micronaut.io/4.10.2/guide/configurationreference.html)
- [Micronaut Guides](https://guides.micronaut.io/index.html)
---

- [Micronaut Maven Plugin documentation](https://micronaut-projects.github.io/micronaut-maven-plugin/latest/)
## Feature jdbc-hikari documentation

- [Micronaut Hikari JDBC Connection Pool documentation](https://micronaut-projects.github.io/micronaut-sql/latest/guide/index.html#jdbc)


## Feature maven-enforcer-plugin documentation

- [https://maven.apache.org/enforcer/maven-enforcer-plugin/](https://maven.apache.org/enforcer/maven-enforcer-plugin/)


## Feature data-jdbc documentation

- [Micronaut Data JDBC documentation](https://micronaut-projects.github.io/micronaut-data/latest/guide/index.html#jdbc)


## Feature serialization-jackson documentation

- [Micronaut Serialization Jackson Core documentation](https://micronaut-projects.github.io/micronaut-serialization/latest/guide/)


## Feature micronaut-aot documentation

- [Micronaut AOT documentation](https://micronaut-projects.github.io/micronaut-aot/latest/guide/)


