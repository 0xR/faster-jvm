---
title: Can JVM Frameworks Match Frontend Speed?
theme: ./slidev-theme-xebia
layout: cover
---

# Can JVM Frameworks Match Frontend Speed?

## A Reality Check for Backend Developer Experience

Modern Frontend vs. Traditional JVM

---
layout: center
---

# The Problem

Modern frontend tooling has set **new expectations** for developer feedback loops

Vitest runs integration tests in **sub-100ms** without service mocking

**Can JVM backend frameworks compete?**

---

# What We're Testing

A controlled comparison of **4 popular JVM frameworks** building identical REST APIs with PostgreSQL persistence

<div class="mt-8"></div>

We'll examine:

- ⚡ **Test execution speed** and developer experience (hot reload, feedback loops)
- 🚀 **Cold start time**, memory consumption, and CPU utilization in production
- 🔥 **GraalVM native image** compilation: ease of adoption and runtime characteristics
- 💰 **Cloud hosting costs** based on actual resource usage patterns

---

# The Contenders

<div class="grid grid-cols-2 gap-8">
<div>

## 🟢 Quarkus
Supersonic Subatomic Java

## 🔵 Micronaut
AOT Compilation for Microservices

</div>
<div>

## 🟠 Ktor
Kotlin-Native Async Framework

## 🟢 Spring Boot
The Traditional Heavyweight

</div>
</div>

---
layout: center
---

# Part 1: Test Execution Speed

**How fast can you iterate?**

---

# Test Reload Performance

Median test execution times across frameworks:

| Framework | Median Time | vs Fastest |
|-----------|-------------|------------|
| 🥇 **Quarkus** | **425 ms** | baseline |
| 🥈 **Ktor** | **1,626 ms** | 3.8× slower |
| 🥉 **Micronaut** | **2,702 ms** | 6.4× slower |
| **Spring Boot** | **3,722 ms** | 8.8× slower |
| **Quarkus Fizzed Watcher** | **5,763 ms** | 13.6× slower |

<!--
These are actual test execution times running the same integration tests
Quarkus is clearly optimized for developer experience
-->

---

# Test Speed: Visual Comparison

```
Quarkus           ████ 425ms
                  
Ktor              ███████████████ 1,626ms
                  
Micronaut         █████████████████████████ 2,702ms
                  
Spring Boot       ███████████████████████████████████ 3,722ms
                  
Quarkus Fizzed    ██████████████████████████████████████████████████ 5,763ms
```

**Quarkus is 8.8× faster than Spring Boot**

---

# What This Means for Developers

<div class="grid grid-cols-2 gap-8">
<div>

## Quarkus: 425ms
- ✅ Sub-second feedback
- ✅ Instant iteration
- ✅ Flow state maintained

</div>
<div>

## Spring Boot: 3,722ms
- ⏳ Wait for feedback
- ⏳ Context switching
- ⏳ Slower development

</div>
</div>

<div class="mt-8"></div>

> **Developer productivity matters.** Fast tests = faster shipping.

---
layout: center
---

# Part 2: GraalVM Native Images

**Compiled ahead-of-time for production performance**

---

# What is GraalVM?

<div class="grid grid-cols-2 gap-8">
<div>

## Traditional JVM
```
Java Code → Bytecode
    ↓
JVM interprets/JIT compiles
    ↓
Machine Code (at runtime)
```

</div>
<div>

## GraalVM Native Image
```
Java Code → Bytecode
    ↓
AOT Compilation (build time)
    ↓
Native Executable
```

</div>
</div>

<div class="mt-8"></div>

> **GraalVM** compiles your Java/Kotlin bytecode into a standalone native executable with no JVM required

---

# The native-image Command

The magic behind GraalVM compilation:

```bash
native-image \
  -jar my-application.jar \
  --no-fallback \
  -H:+ReportExceptionStackTraces \
  -H:ReflectionConfigurationFiles=reflect-config.json \
  -H:ResourceConfigurationFiles=resource-config.json \
  my-app
```

<div class="mt-4"></div>

**What it does:**
- Static analysis of entire application classpath
- Removes unused code (dead code elimination)
- Resolves reflection, resources, proxies at build time
- Generates native machine code for target platform
- Links everything into single executable

---

# How Native Image Works

```
┌─────────────────────────────────────────────────────┐
│  1. Static Analysis                                  │
│     - Analyze reachable code from main()            │
│     - Build complete call graph                     │
│     - Identify reflection, resources, JNI           │
└─────────────────────────────────────────────────────┘
                         ↓
┌─────────────────────────────────────────────────────┐
│  2. Heap Snapshotting                               │
│     - Execute static initializers                   │
│     - Capture initialized state                     │
│     - Embed into binary (build-time init)           │
└─────────────────────────────────────────────────────┘
                         ↓
┌─────────────────────────────────────────────────────┐
│  3. Ahead-of-Time Compilation                       │
│     - Compile all reachable code to native          │
│     - No JIT compiler in final binary               │
│     - Optimize for fast startup                     │
└─────────────────────────────────────────────────────┘
                         ↓
┌─────────────────────────────────────────────────────┐
│  4. Linking                                         │
│     - Create standalone executable                  │
│     - Include minimal runtime (GC, threads)         │
│     - No JRE/JDK dependency                         │
└─────────────────────────────────────────────────────┘
```

---

# Build Time vs Runtime Initialization

<div class="grid grid-cols-2 gap-8">
<div>

## Build Time Init ⚡
**Happens during compilation**

```java
// Executed at build time
static final Config CONFIG = 
  loadConfig();

static final Pattern REGEX = 
  Pattern.compile("[a-z]+");

// Serialized into binary
```

**Benefits:**
- Faster startup
- Lower memory
- Embedded in binary

</div>
<div>

## Runtime Init 🐌
**Happens when app starts**

```java
// Executed at runtime
void onStartup() {
  connectDatabase();
  openNetworkSocket();
  readSystemTime();
}

// Must run every time
```

**Required for:**
- Network connections
- File I/O
- Time-dependent logic
- Random numbers

</div>
</div>

---

# The Closed World Assumption

GraalVM's key constraint:

<div class="mt-4"></div>

> **All code must be known at build time**

<div class="mt-8"></div>

**Challenges:**
- ❌ No dynamic class loading
- ❌ Reflection requires configuration
- ❌ Resources must be registered
- ❌ Proxies must be declared

<div class="mt-8"></div>

**Solutions:**
```json
// reflect-config.json
{
  "name": "com.example.MyClass",
  "allDeclaredMethods": true,
  "allDeclaredFields": true
}
```

Frameworks like Quarkus/Micronaut handle this automatically!

---

# What Doesn't Work with Native Image

Real challenges from our experience:

<div class="grid grid-cols-2 gap-6">
<div>

## ❌ Problems

**Netty Server (Ktor)**
- Default engine incompatible
- Requires extensive reflection

**Dynamic Reflection**
- JDBC drivers (PostgreSQL)
- Serialization libraries
- Logging frameworks
- Entity classes

**Runtime Initialization**
- Vert.x components
- Database connection pools
- Network libraries

**Configuration Files**
- YAML/XML resources
- Not bundled by default

</div>
<div>

## ✅ Solutions

**Use CIO Engine**
```kotlin
// Changed from Netty to CIO
io.ktor.server.cio.EngineMain
```

**Manual Configuration**
```json
{
  "name": "org.postgresql.Driver",
  "allDeclaredConstructors": true
}
```

**Runtime Init Flags**
```properties
--initialize-at-run-time=
  io.vertx.core.logging
--initialize-at-run-time=
  io.vertx.pgclient
```

**Resource Registration**
```json
{ "pattern": ".*\\.yaml" }
```

</div>
</div>

---

# Framework Native Image Support

How frameworks handle these challenges:

| Framework | Reflection Config | JDBC Support | Resources | Complexity |
|-----------|-------------------|--------------|-----------|------------|
| **Quarkus** | ✅ Automatic | ✅ Automatic | ✅ Automatic | 🟢 Easy |
| **Micronaut** | ✅ AOT Processing | ✅ Built-in | ✅ Automatic | 🟢 Easy |
| **Spring Boot** | ✅ AOT Hints | ✅ AOT Processing | ✅ Automatic | 🟡 Moderate |
| **Ktor** | ❌ Manual JSON | ⚠️ Manual | ❌ Manual | 🔴 Complex |

<div class="mt-6"></div>

**Manual Ktor Configuration Required:**
- `reflect-config.json` (72 lines for PostgreSQL + entities)
- `resource-config.json` (YAML, XML, properties)
- `native-image.properties` (runtime initialization flags)

---

# Native Image Build Process

Real-world example from our benchmark:

```bash
# Quarkus native build
./mvnw package -Dnative
# → Compiles for ~3-5 minutes
# → Produces 114 MB executable
# → Startup time: ~0.016s

# Spring Boot native build  
./mvnw -Pnative native:compile
# → Compiles for ~5-8 minutes
# → Produces 149 MB executable
# → Startup time: ~0.045s
```

**Trade-off:** Longer build time (minutes) for faster startup (milliseconds)

---

# Native Image Sizes

All frameworks compiled to **native executables** (no JRE required):

| Framework | Total Image | Native Executable | Base Image | Overhead |
|-----------|-------------|-------------------|------------|----------|
| 🥇 **Micronaut** | **166 MB** | 106 MB | Wolfi Base | ~60 MB |
| 🥈 **Ktor** | **180 MB** | 50 MB ⚡ | Debian Bookworm | ~130 MB |
| 🥉 **Quarkus** | **187 MB** | 114 MB | UBI9 Micro | ~73 MB |
| **Spring Boot** | **360 MB** | 149 MB | UBI9 Minimal | ~211 MB |

<!--
Ktor has the smallest executable but larger base image
Micronaut wins on total image size
Spring Boot is 2× larger than others
-->

---

# Native Image Benefits

<div class="grid grid-cols-2 gap-8">
<div>

## Traditional JVM
- Requires full JRE/JDK
- Slower cold starts
- Higher memory baseline
- JIT warmup time

</div>
<div>

## Native Image
- ✅ Single executable
- ✅ Fast startup (milliseconds)
- ✅ Lower memory footprint
- ✅ Predictable performance

</div>
</div>

<div class="mt-8"></div>

> **Perfect for:** Serverless, containers, microservices, Kubernetes

---

# Image Size Breakdown

What makes up the Docker images:

```
Micronaut (166 MB)
├─ Native Executable: 106 MB
└─ Wolfi Base: ~60 MB

Ktor (180 MB)
├─ Native Executable: 50 MB ⚡ smallest!
└─ Debian Bookworm: ~130 MB

Quarkus (187 MB)
├─ Native Executable: 114 MB
└─ UBI9 Micro: ~73 MB

Spring Boot (360 MB)
├─ Native Executable: 149 MB
└─ UBI9 Minimal: ~211 MB
```

---

# Runtime Memory Usage

From the benchmark results:

| Framework | Runtime Memory | Note |
|-----------|----------------|------|
| **Quarkus** | **11 MB** | ⚡ Lowest memory usage |
| **Micronaut** | **19 MB** | Excellent efficiency |
| **Ktor** | - | Not measured |
| **Spring Boot** | **101 MB** | Highest memory footprint |

**Quarkus uses 90% less memory than Spring Boot**

---

# Performance vs Size Summary

<div class="grid grid-cols-2 gap-8">
<div>

## Test Speed Winner
🥇 **Quarkus**
- 425ms test execution
- 11 MB memory
- 187 MB image

</div>
<div>

## Image Size Winner
🥇 **Micronaut**
- 166 MB total
- 19 MB memory
- 2,702ms tests

</div>
</div>

<div class="mt-8"></div>

## The Trade-off
**Ktor** has the smallest executable (50 MB) but larger base image (180 MB total)

---
layout: center
---

# Key Findings

---

# The Verdict

1. **Quarkus** delivers the best developer experience with **425ms** test execution
2. **Micronaut** produces the smallest Docker images at **166 MB**
3. **Ktor** creates the smallest executables but pays the price on base image size
4. **Spring Boot** lags behind at **3,722ms** tests and **360 MB** images
5. **All frameworks** now support GraalVM native compilation

---

# Quick Comparison Matrix

|  | Test Speed | Image Size | Memory | Best For |
|--|------------|------------|--------|----------|
| **Quarkus** | 🥇 425ms | 187 MB | 🥇 11 MB | Developer productivity |
| **Micronaut** | 2,702ms | 🥇 166 MB | 19 MB | Production efficiency |
| **Ktor** | 1,626ms | 180 MB | - | Kotlin enthusiasts |
| **Spring Boot** | 3,722ms | 360 MB | 101 MB | Enterprise ecosystems |

---

# Who Wins?

<div class="grid grid-cols-2 gap-8">
<div>

## Quarkus If...
- You value fast feedback loops
- Developer experience matters
- You want minimal memory usage
- You need production speed

</div>
<div>

## Micronaut If...
- Image size is critical
- You're cost-conscious
- AOT optimization appeals
- Moderate test speed is fine

</div>
</div>

<div class="mt-8"></div>

## Spring Boot If...
You're willing to trade performance for ecosystem maturity

---
layout: center
---

# Can JVM Match Frontend Speed?

**With the right framework: Yes!**

Quarkus proves JVM backends can deliver **sub-500ms feedback loops**

It's not 2010 anymore—**choose your framework wisely**

---
layout: end
---

# Thank You

Questions?

---
layout: end
---

# Thank You!
