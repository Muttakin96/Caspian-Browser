# ADR 0024 — Kotlin and Rust responsibility boundary

**Status:** Accepted architecture direction; binding technology and detailed crate layout remain open  
**Date:** 2026-12-24

## Context

The original project baseline selected Kotlin and native Android Views/XML but did not include Rust in the architecture. Earlier project decisions explicitly required Rust for performance-sensitive networking, download processing, media/stream processing, and Tor/Arti, while Kotlin remained responsible for Android UI, tabs, profiles, and platform lifecycle. The omission requires an architecture reset before further implementation.

## Decision

1. Kotlin remains the Android application and platform layer. It owns UI, native Views/XML, Activity/Service lifecycle, permissions, notifications, SAF/MediaStore, tabs, split-window presentation, profile registry, browser-session orchestration, and user-facing state.
2. Rust is a required native core for performance-sensitive and platform-independent networking, regular HTTP/HTTPS download processing, reusable network utilities, and media/stream/playlist processing.
3. Cefrium/Chromium remains the browser engine candidate behind an engine-neutral adapter. Rust does not replace the browser engine or own Android UI.
4. Every profile-scoped Rust operation receives an explicit stable profile ID and operation ID. Rust must not use global mutable active-profile state or access another profile's storage, credentials, cache, or transfer state.
5. The Kotlin–Rust binding technology is intentionally not selected in this ADR. A focused integration spike must compare JNI/C ABI, UniFFI, and other viable options for build complexity, safety, callbacks, cancellation, binary size, and long-term maintenance.
6. Keep the current libtorrent4j torrent implementation behind an Arcane-owned contract unless measurement demonstrates a material reason to replace it. The Rust HTTP segment downloader must not duplicate torrent piece scheduling.
7. The single shared Download Acceleration setting controls two independent engine parameters: bounded HTTP Range segment concurrency and bounded torrent peer/connection/piece concurrency.
8. Tor/Arti and per-profile Tor routing are deferred at the user's direction on 2026-12-24. No Tor implementation or dependency is part of the current reset.

## Consequences

- The existing repository is Kotlin-only at the native-core level; Rust source, Cargo workspace, native build integration, and a Kotlin–Rust bridge must be introduced.
- Existing Kotlin features require an ownership and profile-isolation audit before being retained.
- Rust must expose narrow stable contracts, structured errors/events, cancellation, bounded workers/buffers, deterministic shutdown, and no Android UI references.
- Existing source completion labels are not proof of compatibility with this revised architecture.
- No builds or tests are run during implementation; final consolidated verification remains deferred until all roadmap stages are complete.

## Open implementation decisions

- Kotlin–Rust binding technology and code-generation strategy.
- Cargo workspace and crate boundaries.
- Native build integration and reproducible CI/toolchain setup.
- Exact HTTP client/TLS stack and redirect/cookie policy for Arcane-owned downloads.
- Measured default and maximum concurrency for the shared acceleration toggle.
