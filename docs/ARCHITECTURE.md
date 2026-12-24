# Architecture

**Status:** Initial constraints; detailed architecture remains to be designed and reviewed.

## Goals

- Android-first delivery.
- High performance and predictable resource use.
- Modular responsibilities with minimal unnecessary abstraction.
- Extensive browser customization without coupling unrelated subsystems.
- A genuinely engine-agnostic browser boundary.
- Privacy and profile isolation designed into ownership boundaries.

## Engine boundary

Cefrium is the selected initial engine. The verified current candidate is `0.23.0`, published through `https://maven.cefrium.com`. Pin the SDK and its Gradle plugin to the same version. Its documented baseline is JDK 25, Gradle 9.7.1, AGP 9.4, `compileSdk 37`, and `minSdk 29`. Supported ABIs are `arm64-v8a`, `armeabi-v7a`, and `x86_64`. Recheck the official requirements before upgrading. Cefrium remains pre-1.0, so its public API may change between minor releases. It must be integrated behind a browser-engine contract owned by the application architecture.

The contract must not assume Cefrium-specific classes, lifecycle behavior, storage formats, or capabilities as universal browser concepts. Engine-specific behavior belongs inside the Cefrium adapter or an explicitly capability-gated extension.

Future engines must be evaluated on capabilities, Android compatibility, web compatibility, performance, security, licensing, and maintenance. No future engine is preselected.

## UI technology

The initial UI direction is native Android Views with XML layouts, consistent with the established approach in the user's Android projects. Jetpack Compose is not included in the initial stack. Custom visual components and animations should be implemented with native Views where practical, without introducing unnecessary rendering or lifecycle complexity.

## Proposed initial source organization

Start with one Android application module and organize code by responsibility. This is a package layout, not a commitment to create a separate Gradle module for every feature:

- `app`: application setup and dependency wiring.
- `browser`: browser-level state and navigation coordination.
- `engine/api`: application-owned engine contracts and capability definitions.
- `engine/cefrium`: Cefrium adapter implementation.
- `tabs`, `profiles`, `bookmarks`, `history`, `downloads`, `privacy`, `settings`, `storage`: feature and data responsibilities.
- `ui`: screens, reusable Views, XML layouts, and presentation resources.

Extract Gradle modules only when a concrete dependency, build-time, or isolation benefit is established.

## Candidate responsibility areas

These are responsibility areas, not a finalized Gradle module list:

- **Application/UI:** screens, user interaction, and presentation.
- **Browser domain:** tabs, navigation intent, profiles, and browser-level state.
- **Engine integration:** engine contract, Cefrium adapter, and engine lifecycle.
- **Storage:** bookmarks, history, preferences, and browser data ownership.
- **Networking/privacy policy:** content filtering, proxy policy, and privacy controls.
- **Downloads/media:** download lifecycle and supported media workflows.

The initial module boundaries should be kept as small as practical. Split into Gradle modules only when there is a concrete benefit in dependency control, build performance, isolation, or maintainability.

## State and lifecycle

State ownership, process-death recovery, tab restoration, profile data boundaries, and engine instance lifecycle require explicit design before implementation. Avoid duplicate sources of truth and unnecessary background work.

## Open decisions

- Application ID and versioning.
- Minimum and target Android SDK.
- Kotlin/Gradle/Android Gradle Plugin versions.
- UI toolkit and navigation approach.
- Initial Gradle module structure.
- Cefrium artifact/distribution and exact supported API surface.
- Storage technology and migration policy.
- Profile isolation model.
