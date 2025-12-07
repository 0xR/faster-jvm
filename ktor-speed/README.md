# ktor-speed

This project demonstrates a Ktor application with **GraalVM Native Image** support for ultra-fast startup times and reduced memory footprint.

Here are some useful links:

- [Ktor Documentation](https://ktor.io/docs/home.html)
- [Ktor GraalVM Guide](https://ktor.io/docs/graalvm.html)
- [Ktor GitHub page](https://github.com/ktorio/ktor)
- The [Ktor Slack chat](https://app.slack.com/client/T09229ZC6/C0A974TJ9). You'll need to [request an invite](https://surveys.jetbrains.com/s3/kotlin-slack-sign-up) to join.

## Features

| Name                                                                   | Description                                                                        |
| ------------------------------------------------------------------------|------------------------------------------------------------------------------------ |
| [Routing](https://start.ktor.io/p/routing)                             | Provides a structured routing DSL                                                  |
| [kotlinx.serialization](https://start.ktor.io/p/kotlinx-serialization) | Handles JSON serialization using kotlinx.serialization library                     |
| [Content Negotiation](https://start.ktor.io/p/content-negotiation)     | Provides automatic content conversion according to Content-Type and Accept headers |
| [Postgres](https://start.ktor.io/p/postgres)                           | Adds Postgres database to your application                                         |
| **GraalVM Native Image**                                                | Compiles to native executable for instant startup                                  |
| **CIO Engine**                                                          | Coroutine-based I/O engine compatible with GraalVM                                 |

## GraalVM Native Image

This application uses **GraalVM Native Image** to compile into a native executable. Key benefits:

- **Instant startup**: Starts in milliseconds instead of seconds
- **Lower memory footprint**: Significantly reduced RAM usage
- **No JVM required at runtime**: Standalone native binary

### Important Notes

- Uses the **CIO engine** (Coroutine-based I/O) instead of Netty, as required by GraalVM
- Reflection configuration is provided in `src/main/resources/META-INF/native-image/`
- Resource configuration ensures YAML and XML files are included in the native image

## Building & Running

### Standard JAR Build

| Task                                                          | Description       |
| ---------------------------------------------------------------|------------------- |
| `mvn test`                                                    | Run the tests     |
| `mvn package`                                                 | Build the project |
| `java -jar target/ktor-speed-0.0.1-jar-with-dependencies.jar` | Run the server    |

### Native Image Build

To build a native image locally (requires GraalVM):

```bash
# Install GraalVM and set JAVA_HOME to GraalVM
mvn package -Pnative

# Run the native executable
./target/ktor-speed-native
```

### Docker Build (Recommended)

The easiest way to build and run the native image:

```bash
# Build the Docker image with native executable
./build-image.sh

# Run the container
./run-image.sh
```

The Docker build uses a multi-stage process:

1. **Stage 1**: Builds fat JAR with Maven
2. **Stage 2**: Compiles native image using GraalVM
3. **Stage 3**: Creates minimal runtime container with the native executable

If the server starts successfully, you'll see the following output:

```text
2024-12-04 14:32:45.584 [main] INFO  Application - Application started in 0.303 seconds.
2024-12-04 14:32:45.682 [main] INFO  Application - Responding at http://0.0.0.0:8080
```

## Configuration Files

- `src/main/resources/META-INF/native-image/reflect-config.json`: Reflection configuration for GraalVM
- `src/main/resources/META-INF/native-image/resource-config.json`: Resource bundling configuration
- `src/main/resources/application.yaml`: Application configuration
