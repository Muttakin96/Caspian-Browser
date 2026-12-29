# ADR 0004: Android project baseline

**Status:** Accepted; Cefrium maintenance version updated 2026-12-26  
**Date:** 2026-12-24

## Decision

- One Gradle application module (`:app`), organized by responsibility.
- Kotlin with native Android Views and XML layouts; no Jetpack Compose.
- Application ID `com.revivelabs.caspianbrowser`, display name `Caspian Browser`, initial version `0.1.0` / code `1`.
- AGP `9.4.0`, Gradle `9.7.1`, JDK `25`, compile/target SDK `37`, min SDK `29`, and Cefrium SDK/plugin `0.24.0`.
- Cefrium's documented AndroidX runtime dependencies and supported ABIs.
- Generated Caspian portal artwork is used for the Android adaptive launcher icon.

## Rationale

This is the smallest project shape that supports the selected engine and native UI approach without prematurely splitting features into Gradle modules. The pinned toolchain versions have been cross-checked against the published compatibility requirements: AGP 9.4 requires Gradle 9.6.0 or newer; Gradle 9.7.1 supports running on JDK 25; AGP 9.4 itself has a JDK 17 minimum; and Cefrium's adoption guidance specifies JDK 25 for its published SDK classes. AGP 9.4 supplies built-in Kotlin with KGP 2.2.10, so the project does not need a separate Kotlin Gradle plugin version declaration.

Cefrium 0.24.0 was selected as the current release because Cefrium states that Chromium security fixes arrive in the next release and are not backported. The update is paired: the `com.cefrium` Gradle plugin and `cefrium-sdk` are both pinned to 0.24.0. The 0.24.0 release notes do not report breaking changes to the adapter's existing public lifecycle/navigation/download APIs; new features are not adopted in this update. Cefrium's published dependency inventory lists Guava 33.7.2-jre, above the plugin's enforced minimum of 31. The app's direct dependency catalog has no separate Guava declaration. This is published-inventory/source review only: the actual resolved project graph, plugin enforcement, artifact resolution, adapter compilation and package-size effect remain unverified until Stage 8.

References:
- https://cefrium.com/releases/
- https://cefrium.com/components/
- https://cefrium.com/guides/adopting-cefrium/
- https://developer.android.com/build/releases/agp-9-4-0-release-notes
- https://developer.android.com/build/releases/about-agp
- https://docs.gradle.org/9.7.1/release-notes.html
- https://docs.gradle.org/9.7.1/userguide/compatibility.html

## Consequences and constraints

- Cefrium is pre-1.0; keep its types out of app/domain/UI code except within the adapter.
- JDK 25 is required to read Cefrium's published Java 25 classes. App-owned bytecode initially targets JVM 17.
- Cefrium 0.24.0 adds unpacked extension support and about 4.7 MB per ABI to the AAR. Caspian does not enable or expose extensions in this update.
- The plugin enforces Guava 31+. The published Cefrium 0.24.0 inventory reports Guava 33.7.2-jre; confirm the actual selected graph during Stage 8.
- Version compatibility and dependency inventory are documentation-verified, not build-verified. No build or test was run.
- The official Gradle 9.7.1 wrapper scripts/JAR and checksum-pinned distribution properties are committed. Wrapper execution and project build verification remain deferred to Stage 8.
