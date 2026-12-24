# Arcane Browser

An Android-first browser project focused on performance, flexibility, customization, modularity, and privacy.

## Current decisions

- **Repository:** `Muttakin96/Arcane-Browser` (private)
- **Platform:** Android first; iOS is a possible future platform.
- **Initial engine:** Cefrium `0.23.0`, behind a genuinely engine-agnostic boundary.
- **UI:** Kotlin, native Android Views, and XML; Jetpack Compose is excluded.
- **Application ID:** `com.revivelabs.arcanebrowser`
- **Backend:** None planned.

## Android baseline

JDK `25`, Gradle `9.7.1`, AGP `9.4.0`, compile/target SDK `37`, min SDK `29`, Cefrium SDK/plugin `0.23.0`; ABIs `arm64-v8a`, `armeabi-v7a`, and `x86_64`. Recheck the official requirements when upgrading Cefrium. See [ADR 0004](docs/DECISIONS/0004-android-project-baseline.md).

## Project status

The initial Android scaffold is committed: one `:app` module, a native XML activity shell, Cefrium and its documented runtime dependencies, and generated adaptive launcher resources. Cefrium is not yet instantiated; browser lifecycle and the engine adapter remain future work. The project has not been built or runtime-tested.

## Development

Use JDK 25, Gradle 9.7.1, and Android SDK platform 37. Run `gradle :app:assembleDebug` from the repository root once configured. The Gradle wrapper is not yet committed. Scaffold presence is not evidence of a successful build.

## Documentation

Documentation is maintained alongside implementation. See [roadmap](docs/ROADMAP.md), [architecture](docs/ARCHITECTURE.md), [security](docs/SECURITY.md), and [testing](docs/TESTING.md).
