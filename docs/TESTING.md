# Testing and verification

**Status:** Initial policy; no build or runtime verification has been performed.

## Current scaffold

Gradle Kotlin DSL configuration, version catalog, one Android app module, XML activity layout, manifest, and launcher resources are present. They have not been compiled. The Gradle wrapper is not yet committed.

## Verification principles

- Define expected behavior before implementing a feature.
- Test lifecycle transitions, failure paths, and state restoration.
- Verify profile isolation and privacy behavior with explicit test cases.
- Measure CPU, memory, startup, page-load, and battery impact before claiming performance improvements.
- Record device, Android version, engine version, steps, and observed result.
- Keep test claims limited to environments actually tested.

## Planned coverage

- Build/configuration verification on JDK 25, Gradle 9.7.1, Android SDK 37, AGP 9.4.0.
- Unit tests for browser-domain state and policy.
- Adapter/contract tests for engine integration.
- Instrumented tests for navigation, tabs, lifecycle, and permissions.
- Regression tests for storage, profiles, filtering, downloads, and routing.
- Manual compatibility and performance checks on agreed devices.

## Build policy

A build must be explicitly authorized. A successful build is not proof of runtime correctness. The first authorized build should verify Gradle dependency resolution, Cefrium plugin/resource generation, Kotlin compilation, Android resource processing, and packaging for supported ABIs.
