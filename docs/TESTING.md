# Testing and verification

**Status:** Verification plan for Stage 8. The Gradle 9.7.1 wrapper, Rust toolchain pin, Cargo.lock and cargo-ndk 3.5.4 enforcement are committed. No project build, Rust compilation, Android build, or runtime test has yet been performed.

## Current scaffold

Gradle Kotlin DSL configuration, version catalog, one Android app module, XML layouts, manifest, launcher resources, and the pinned Gradle wrapper are present. They have not been compiled.

## Verification principles

- Define expected behavior before implementing a feature.
- Test lifecycle transitions, failure paths, and state restoration.
- Verify profile isolation and privacy behavior with explicit test cases.
- Measure CPU, memory, startup, page-load, and battery impact before claiming performance improvements.
- Record device, Android version, engine version, steps, and observed result.
- Keep test claims limited to environments actually tested.

## Planned coverage

- Build/configuration verification on JDK 25, Gradle 9.7.1, Android SDK 37, AGP 9.4.0.
- Build the optimized release AAB and inspect Play-style ABI-specific APK splits; record compressed download and installed sizes separately for arm64-v8a, armeabi-v7a, and x86_64.
- Verify R8/resource shrinking does not break JNI registration, Cefrium initialization, browser navigation, media, downloads, or manifest-declared Android components.
- Unit tests for browser-domain state and policy.
- Adapter/contract tests for engine integration.
- Instrumented tests for navigation, tabs, lifecycle, and permissions.
- Regression tests for storage, profiles, filtering, downloads, and routing.
- Manual compatibility and performance checks on agreed devices.

## Build policy

Stage 8 is the authorized verification phase once implementation/source audits are complete. A successful build is not proof of runtime correctness. The first Stage 8 build must verify Gradle dependency resolution, Cefrium plugin/resource generation, Kotlin compilation, Android resource processing, Rust/JNI compilation, and packaging for supported ABIs. Use GitHub Actions for reproducible CI; do not claim device/runtime verification until the resulting APK is installed and exercised on the agreed Android device(s).