# Architecture

**Status:** Initial Android scaffold; browser-domain and engine lifecycle architecture remain to be designed.

## Goals
- Android-first delivery.
- High performance and predictable resource use.
- Modular responsibilities without unnecessary abstraction.
- Extensive customization without unrelated subsystem coupling.
- A genuinely engine-agnostic browser boundary.
- Privacy and profile isolation designed into ownership boundaries.

## Android baseline

One Gradle application module (`:app`), Kotlin, and native Android Views/XML. Application ID: `com.revivelabs.arcanebrowser`; initial version: `0.1.0` / code `1`. Baseline: minSdk 29, compileSdk 37, targetSdk 37, JDK 25, Gradle 9.7.1, AGP 9.4.0. AGP 9 built-in Kotlin support is used; the legacy `org.jetbrains.kotlin.android` plugin is not applied. App-owned bytecode initially targets JVM 17; JDK 25 is required to read Cefrium's published Java 25 classes.

Cefrium SDK/plugin are pinned to `0.23.0`. Documented ABIs: `arm64-v8a`, `armeabi-v7a`, `x86_64`. Maven repository: `https://maven.cefrium.com`. Recheck requirements before upgrades. Cefrium is pre-1.0 and its public API may change between minor releases.

## Engine boundary

Cefrium is the selected initial engine, not the architecture itself. Keep it behind an application-owned browser-engine contract. Cefrium-specific classes, lifecycle behavior, storage formats, and assumptions must not leak into browser-domain or UI code. Engine-specific behavior belongs inside its adapter or an explicitly capability-gated extension.

Future engines must be evaluated on capabilities, Android/web compatibility, performance, security, licensing, and maintenance. No future engine is preselected.

## UI technology

Use native Android Views with XML layouts. Jetpack Compose is not part of the initial stack. Prefer native Views for custom components and animations without unnecessary rendering or lifecycle complexity.

## Initial source organization

Keep one app module. Organize by responsibility as implementation grows:
- `browser`: browser-level state and navigation coordination.
- `engine/api`: application-owned engine contracts and capability definitions.
- `engine/cefrium`: Cefrium adapter.
- `tabs`, `profiles`, `bookmarks`, `history`, `downloads`, `privacy`, `settings`, `storage`: feature/data responsibilities.
- `ui`: screens, reusable Views, XML layouts, and presentation resources.

These are package responsibilities, not a commitment to create a Gradle module per feature. Extract modules only for a concrete dependency, build-time, isolation, or maintainability benefit.

## State and lifecycle

Cefrium's View API creates a surface-backed browser with `CefriumBrowser.createWithSurface(activity)`. Its documented lifecycle requires forwarding `onPause()` / `onResume()` and calling `close()` when finished; browser methods are UI-thread-only. Do not instantiate it in the initial activity shell. Define ownership and cleanup around tabs, profiles, activity recreation, and process death before wiring it into UI.

## Current implementation boundary

The initial activity is a visual shell only. It does not create a browser, navigate, or persist state. Cefrium is declared as a dependency but is not yet invoked.
