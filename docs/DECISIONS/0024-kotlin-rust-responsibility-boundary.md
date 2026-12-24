# ADR 0024 — Kotlin and Rust responsibility boundary

**Status:** Accepted  
**Date:** 2026-12-24

## Context

The original project baseline selected Kotlin and native Android Views/XML but did not include Rust in the architecture. Earlier project decisions required Rust for performance-sensitive networking, download processing, and media/stream processing, while Kotlin remained responsible for Android UI, tabs, profiles, and platform lifecycle. The omission required an architecture reset before further implementation.

## Decision

1. Kotlin remains the Android application and platform layer. It owns UI, native Views/XML, Activity/Service lifecycle, permissions, notifications, SAF/MediaStore, tabs, split-window presentation, profile registry, browser-session orchestration, browser-engine adaptation, and user-facing state.
2. Rust is a required native core for performance-sensitive and platform-independent networking, regular HTTP/HTTPS download processing, reusable network utilities, and media/stream/playlist processing where required.
3. Cefrium/Chromium remains the browser engine behind an engine-neutral adapter. Rust does not replace the browser engine or own Android UI.
4. Every profile-scoped Rust operation receives an explicit stable profile ID and operation ID. Rust must not use global mutable active-profile state or access another profile's storage, credentials, cache, or transfer state.
5. **Direct JNI is the accepted Kotlin–Rust bridge**, shared with StreamPortal. Use the Rust `jni` crate and matching Kotlin native declarations. Do not introduce UniFFI or another parallel binding framework unless the project owner explicitly approves revisiting this decision. See ADR 0011.
6. Keep the current libtorrent4j torrent implementation behind an Arcane-owned contract unless measurement demonstrates a material reason to replace it. The Rust HTTP segment downloader must not duplicate torrent piece scheduling.
7. The single shared Download Acceleration setting controls two independent engine parameters: bounded HTTP Range segment concurrency and bounded torrent peer/connection/piece concurrency.
8. Tor/Arti and per-profile Tor routing are deferred at the user's direction on 2026-12-24. No Tor implementation or dependency is part of the current implementation pass.
9. Keep the smallest practical crate layout: `arcane-core` for platform-independent identity/operation contracts, `arcane-net` for reusable HTTP transport, and `arcane-jni` for thin Android JNI exports. Avoid adding crates or abstraction layers without a concrete ownership or technical need.

## Consequences

- Kotlin and Rust responsibilities are explicit; browser page networking and playback remain in Chromium/Cefrium unless a separately approved feature changes that boundary.
- Direct JNI requires careful manual management of exported symbols, JNI references, threading, cancellation, errors, and native resource ownership.
- Rust must expose narrow contracts, structured errors/events, cancellation, bounded workers/buffers, deterministic cleanup, and no Android UI references.
- Existing Kotlin features require an ownership and profile-isolation audit before being retained or adapted.
- Existing source completion labels are not proof of compatibility with the revised architecture.
- No builds or tests are run during implementation; final consolidated verification remains deferred until all implementation stages are complete.

## Implementation status

The root Cargo workspace, three-crate layout, direct JNI bridge, Kotlin compatibility handshake, cargo-ndk Gradle integration, and source-level HTTP GET/HEAD streaming entry points are present. They have not been built or runtime-verified. The HTTP transport is not yet connected to Cefrium download execution. Authentication/cookie integration, Android trust-store/proxy compatibility, transfer management, and measured acceleration limits remain open implementation work.
