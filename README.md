# Arcane Browser

An Android-first browser focused on performance, flexibility, profile isolation, customization, and privacy.

## Current architecture

- **Android application:** Kotlin with native Android Views/XML. Jetpack Compose is excluded.
- **Native core:** Rust is a required part of the architecture for performance-sensitive networking, regular HTTP/HTTPS download processing, reusable network utilities, and media/stream/playlist processing.
- **Kotlin–Rust bridge:** Direct JNI, standardized with StreamPortal; UniFFI is not used.
- **Browser engine:** Cefrium 0.23.0 is the initial Chromium integration candidate behind an engine-neutral adapter.
- **Torrent engine:** Existing libtorrent4j 2.1.0-39 implementation remains the initial candidate behind an Arcane-owned contract; replacement requires measured evidence.
- **Profiles:** Strict isolation across browser storage, preferences, network requests, transfers, and Rust-owned temporary state.
- **Tabs:** One shared tab collection for normal and split-window browsing.
- **Downloads:** One shared Download Acceleration setting controls HTTP Range segmentation and torrent peer/connection concurrency separately.
- **Tor:** Deferred; no Arti, Orbot, bundled daemon, Tor settings, or Tor routing code in the current implementation pass.
- **Backend:** None planned.

## Android baseline

The existing Android project baseline is JDK 25, Gradle 9.7.1, AGP 9.4.0, compile/target SDK 37, min SDK 29, Cefrium 0.23.0, and ABIs arm64-v8a, armeabi-v7a, and x86_64. These values are inherited from the initial scaffold and must be revalidated as part of the architecture reset. See [ADR 0004](docs/DECISIONS/0004-android-project-baseline.md).

## Reset status

The original source is being audited for selective reuse. A root Cargo workspace and a minimal pure-Rust core crate now define profile identity, operation identity, typed errors, and cooperative cancellation. Direct JNI is the approved bridge standard, but Arcane's JNI bindings, Android native build integration, and actual Rust networking/download/media engines are not implemented yet.

No builds or tests have been run. Per project instruction, verification is deferred until all implementation stages are complete.

## Documentation

- [Architecture](docs/ARCHITECTURE.md)
- [Implementation roadmap](docs/ROADMAP.md)
- [Architecture reset source audit](docs/RESET_AUDIT.md)
- [Changelog](docs/CHANGELOG.md)
- [Decisions](docs/DECISIONS/)
- [Testing plan](docs/TESTING.md)
- [Third-party notices](docs/THIRD_PARTY_NOTICES.md)
