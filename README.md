# JVM Framework Performance Comparison

## Docker Image Size Comparison

Images built by `build-image.sh` scripts:

| Framework | Image Type | Total Size | Main Component | Component Size | Base/Runtime | Runtime Memory | Notes |
|-----------|-----------|------------|----------------|----------------|--------------|----------------|-------|
| **Quarkus** | Native | **187 MB** | Native Executable | **114 MB** | UBI9 Micro | **11 MB** | Lowest memory usage ⚡ |
| **Micronaut** | Native | **166 MB** | Native Executable | **106 MB** | Wolfi Base | **19 MB** | Smallest overall image |
| **Ktor** | Native | **180 MB** | Native Executable | **50 MB** | Debian Bookworm | - | Smallest executable |
| **Spring Boot** | Native | **360 MB** | Native Executable | **149 MB** | UBI9 Minimal | **101 MB** | Uses Cloud Native Buildpacks |

### Key Findings

1. **Micronaut Native** achieves the smallest overall image at 166 MB using Wolfi base image with docker-native packaging
2. **Ktor Native** has the smallest executable (50 MB) but 180 MB total due to Debian Bookworm base
3. **Quarkus Native** produces a 187 MB image with a 114 MB native executable on UBI9 Micro
4. **Spring Boot Native** creates a 360 MB image with 149 MB executable using Cloud Native Buildpacks on UBI9 Minimal
5. All frameworks now use native compilation for faster startup and lower memory footprint
6. Native executable sizes range from 50-149 MB depending on the framework and optimization

### Image Breakdown

**All images are now Native:**
- Use minimal base images (Wolfi, UBI Micro/Minimal, Debian Bookworm)
- Single native executable contains all application code
- No JRE/JDK required at runtime
- Faster startup times and lower memory footprint
- Base image choice significantly impacts total size:
  - Wolfi Base (Micronaut): ~60 MB overhead
  - UBI9 Micro (Quarkus): ~73 MB overhead  
  - Debian Bookworm (Ktor): ~130 MB overhead
  - UBI9 Minimal (Spring): ~211 MB overhead

---

## Test Execution Times

### Quarkus

- 360 ms
- **425 ms** ← Median ⚡ Fastest
- 545 ms

### Quarkus Fizzed Watcher

- 5621 ms
- **5763 ms** ← Median
- 5860 ms

### Ktor

- 1554 ms
- **1626 ms** ← Median
- 1686 ms

### Micronaut

- 2628 ms
- **2702 ms** ← Median
- 2747 ms

### Spring Boot

- 3649 ms
- **3722 ms** ← Median
- 3774 ms

---

## Performance Summary

| Framework                  | Median Time | vs Quarkus    | vs Ktor               | vs Micronaut          | vs Spring             | vs Quarkus FW         |
|----------------------------|-------------|---------------|-----------------------|-----------------------|-----------------------|-----------------------|
| **Quarkus**                | **425 ms**  | 1.00×         | 0.26× (3.83× faster)  | 0.16× (6.36× faster)  | 0.11× (8.75× faster)  | 0.07× (13.56× faster) |
| **Ktor**                   | **1626 ms** | 3.83× slower  | 1.00×                 | 0.60× (1.66× faster)  | 0.44× (2.29× faster)  | 0.28× (3.54× faster)  |
| **Micronaut**              | **2702 ms** | 6.36× slower  | 1.66× slower          | 1.00×                 | 0.73× (1.38× faster)  | 0.47× (2.13× faster)  |
| **Spring Boot**            | **3722 ms** | 8.75× slower  | 2.29× slower          | 1.38× slower          | 1.00×                 | 0.65× (1.55× faster)  |
| **Quarkus Fizzed Watcher** | **5763 ms** | 13.56× slower | 3.54× slower          | 2.13× slower          | 1.55× slower          | 1.00×                 |

---

## Quick Comparison Matrix

Use this table to quickly find "How much slower is X compared to Y?"

|                            | vs Quarkus   | vs Ktor      | vs Micronaut | vs Spring    | vs Quarkus FW |
|----------------------------|--------------|--------------|--------------|--------------|---------------|
| **Quarkus**                | baseline     | 3.8× faster  | 6.4× faster  | 8.8× faster  | 13.6× faster  |
| **Ktor**                   | 3.8× slower  | baseline     | 1.7× faster  | 2.3× faster  | 3.5× faster   |
| **Micronaut**              | 6.4× slower  | 1.7× slower  | baseline     | 1.4× faster  | 2.1× faster   |
| **Spring Boot**            | 8.8× slower  | 2.3× slower  | 1.4× slower  | baseline     | 1.5× faster   |
| **Quarkus Fizzed Watcher** | 13.6× slower | 3.5× slower  | 2.1× slower  | 1.5× slower  | baseline      |

---

## Key Findings

1. **Quarkus** is the clear winner with median test execution time of **425 ms**
2. **Quarkus Fizzed Watcher** is the slowest at **5763 ms** - over 13× slower than regular Quarkus
3. **Spring Boot** comes in at **3722 ms** - nearly 9× slower than Quarkus
4. **Ktor** offers a good middle ground at **1626 ms** - 3.8× slower than Quarkus but 2.3× faster than Spring
5. **Micronaut** performs between Ktor and Spring at **2702 ms**

### Performance Ranking

1. 🥇 Quarkus: 425 ms
2. 🥈 Ktor: 1626 ms (3.8× slower than #1)
3. 🥉 Micronaut: 2702 ms (6.4× slower than #1)
4. Spring Boot: 3722 ms (8.8× slower than #1)
5. Quarkus Fizzed Watcher: 5763 ms (13.6× slower than #1) 
