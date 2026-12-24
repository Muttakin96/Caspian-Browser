# ADR 0004: Android project baseline

**Status:** Accepted for the initial scaffold  
**Date:** 2026-12-24

## Decision

- One Gradle application module (`:app`), organized by responsibility.
- Kotlin with native Android Views and XML layouts; no Jetpack Compose.
- Application ID `com.revivelabs.arcanebrowser`, display name `Arcane Browser`, initial version `0.1.0` / code `1`.
- AGP `9.4.0`, Gradle `9.7.1`, JDK `25`, compile/target SDK `37`, min SDK `29`, and Cefrium SDK/plugin `0.23.0`.
- Cefrium's documented AndroidX runtime dependencies and supported ABIs.
- Generated Arcane portal artwork is used for the Android adaptive launcher icon.

## Rationale

This is the smallest project shape that supports the selected engine and native UI approach without prematurely splitting features into Gradle modules. Cefrium's official 0.23.0 quickstart specifies the toolchain floor and View API entry point. The scaffold includes the SDK dependency but does not instantiate a browser; that requires a separately reviewed lifecycle and engine-boundary implementation.

## Consequences and constraints

- Cefrium is pre-1.0; keep its types out of app/domain/UI code except within the future adapter.
- JDK 25 is required to read Cefrium's published Java 25 classes. App-owned bytecode initially targets JVM 17.
- The scaffold is not build-verified. No build was run.
- Gradle wrapper scripts/JAR are not included yet; a verified wrapper can be added from the pinned distribution.
