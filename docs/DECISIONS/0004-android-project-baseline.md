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

This is the smallest project shape that supports the selected engine and native UI approach without prematurely splitting features into Gradle modules. The pinned toolchain versions have now been cross-checked against the published compatibility requirements: AGP 9.4 requires Gradle 9.6.0 or newer; Gradle 9.7.1 supports running on JDK 25; AGP 9.4 itself has a JDK 17 minimum; and Cefrium's adoption guidance specifies JDK 25 for its published SDK classes. AGP 9.4 supplies built-in Kotlin with KGP 2.2.10, so the project does not need a separate Kotlin Gradle plugin version declaration. References: https://developer.android.com/build/releases/agp-9-4-0-release-notes, https://developer.android.com/build/releases/about-agp, https://docs.gradle.org/9.7.1/release-notes.html, https://docs.gradle.org/9.7.1/userguide/compatibility.html, https://cefrium.com/guides/adopting-cefrium/.

## Consequences and constraints

- Cefrium is pre-1.0; keep its types out of app/domain/UI code except within the future adapter.
- JDK 25 is required to read Cefrium's published Java 25 classes. App-owned bytecode initially targets JVM 17.
- The version compatibility is documentation-verified, not build-verified. No build or test was run.
- Gradle wrapper scripts/JAR are not included yet. The selected wrapper distribution remains Gradle 9.7.1; adding and verifying the wrapper is still open.
