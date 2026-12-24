# Arcane Browser Architecture

**Status:** Architectural reset in progress. The initial Rust workspace and platform-independent core contract now exist. Kotlin–Rust binding, Android native build integration, networking implementation, and source migration remain pending. Existing Kotlin/Cefrium source is a legacy implementation baseline and candidate for selective reuse, not automatically accepted as compliant. No builds or tests have been run.

## Goals and constraints

- Android-first browser; future platforms are outside current implementation scope.
- High performance, predictable memory use, low idle CPU/battery use, and bounded background work.
- Kotlin owns Android UI/platform lifecycle; Rust owns performance-sensitive networking and processing.
- Native Android Views/XML only. Jetpack Compose is excluded.
- Browser-engine APIs stay behind an application-owned adapter.
- Complete isolation between user-created browser profiles.
- Minimal modules and abstractions; split components only where ownership, lifecycle, security, or measured performance justifies them.
- Premium-minimal Arcane identity with refined, responsive, restrained animations. Respect reduced-motion/accessibility settings and avoid expensive continuous effects.

## Technology ownership

### Kotlin / Android

Kotlin owns Android entry points, Activities/Services, notifications, permissions, SAF/MediaStore, lifecycle, native Views/XML UI, Settings, tabs, tab ordering/selection, split-window presentation, profile registry, browser-session orchestration, browser-engine adapter, user consent, and Android-facing persistence/coordination.

### Rust core

Rust is a required part of the architecture. It owns platform-independent, performance-sensitive work where it provides a concrete benefit:
- HTTP/HTTPS networking for Arcane-owned transfer features.
- Regular download transfer processing, including optional segmented HTTP Range downloads, bounded concurrency, safe assembly, cancellation, pause/resume coordination, and single-stream fallback.
- Reusable network utilities and transfer primitives.
- Media/stream manifest and playlist processing where required by an approved feature.
- Other CPU-/I/O-intensive processing only where profiling justifies native implementation.

Rust must not duplicate stable Android or browser-engine capabilities. Each subsystem needs a narrow Kotlin-facing contract, explicit ownership, bounded workers/buffers, cancellation, structured errors/events, and deterministic cleanup.

### Initial Rust scaffold

A root Cargo workspace and rust/arcane-core library now exist. The first crate defines:
- ProfileId: validated opaque profile identity supplied by Kotlin.
- OperationId: correlation identity for one operation.
- CancellationToken: cooperative shared cancellation.
- CoreError / CoreResult: typed boundary errors.

This is only a foundational scaffold. It does not yet perform networking/download/media work and is not yet callable from Android. Do not claim Rust integration is complete until the binding and Android native build are implemented and verified.

### Browser engine

Cefrium 0.23.0 is the current initial Chromium integration candidate, not the architecture itself. Keep it behind an engine-neutral adapter. Chromium remains responsible for rendering and normal web-page execution; Rust does not replace the browser engine. Cefrium-specific types and lifecycle assumptions must not leak into browser-domain, profile, Rust-core, or UI code.

Cefrium is pre-1.0. Existing adapter assumptions require compile/runtime verification after the revised foundation is in place. Future engine changes require evaluation of capability, compatibility, performance, security, licensing, and maintenance.

### Torrent engine

The current source uses libtorrent4j 2.1.0-39 with Android native artifacts. Preserve it initially behind an Arcane-owned torrent contract. Do not replace it with a Rust torrent engine unless measured evidence demonstrates a material benefit in performance, reliability, package size, maintenance, or profile isolation. Torrent acceleration adjusts peer/connection and piece-transfer concurrency through the torrent engine; it does not reuse HTTP segmentation.

## Kotlin–Rust boundary

The shared Kotlin–Rust bridge standard is **direct JNI**. This is the same bridge technology already implemented by StreamPortal. Do not introduce UniFFI or a second binding framework in Arcane Browser.

Arcane's JNI integration must use a narrow, stable native API with explicit handle ownership, profile/operation identity, cancellation, structured errors, bounded callbacks/events, and deterministic shutdown. Keep JNI entry points thin; move networking and processing logic into Rust. Avoid per-chunk or per-frame JNI calls where batching is practical. Kotlin owns Android lifecycle and authorization; Rust must not retain Activity, View, or Context references.

Use the `jni` Rust crate and Android `System.loadLibrary`/Kotlin `external` declarations, with exported symbols and signatures kept synchronized. Native library packaging and supported ABIs must be handled by the Android build integration. Do not claim the bridge is integrated until the native build, load path, method signatures, lifecycle, and error/cancellation paths are implemented and later verified.

Boundary requirements:
- Every profile-scoped request carries explicit ProfileId and OperationId.
- Kotlin owns profile authorization and observer attachment/detachment.
- Rust never owns Android Views, Activities, Context objects, or UI state.
- Cancellation and completion are idempotent; events correlate to operation and profile.
- No callbacks into destroyed Activities, unbounded queues, busy polling, or per-chunk UI callbacks.
- Bounded worker counts, buffers, and concurrent transfers.
- Stable app-level error categories; native implementation errors do not leak into UI.
- Rust cannot read another profile's storage, credentials, cache, or transfer state through a caller-supplied path.
- Paths and output destinations are validated by their owning layer.

## Profile isolation

Profiles are independent browser identities, not visual presets. Each normal profile has a stable opaque ID and isolated browser-engine context, cookies, cache, local storage, IndexedDB, service workers, permissions, history, bookmarks, preferences, network policy, transfer ownership, and Rust-side temporary state.

Every Rust request must carry a profile identity and be authorized against Kotlin's profile registry. Rust must not infer a profile from the active tab or use a mutable global current-profile value. Profile deletion must stop/reject new work, cancel or finish owned operations according to policy, clear profile-owned Rust state, then remove browser/app storage. Cross-profile sharing is prohibited unless explicitly requested and documented.

Private browsing is ephemeral and must not write persistent history, cookies, profile metadata, or Rust transfer metadata. Explicitly saved downloads may remain in the user-selected destination; temporary private transfer state is discarded when the private context ends. Existing private-context behavior must be re-audited against revised ownership.

## Tabs and split window

Use one shared tab collection. Split view displays two entries from that collection; it does not create a separate tab universe or duplicate tab records. Each tab retains its owning profile and independent navigation/session state. Focus determines which tab receives shared address/navigation controls. Split presentation is Kotlin-owned.

Existing source uses a two-live-browser-instance budget and disables split view while private tabs exist. Treat this as the current resource-policy candidate; preserve unless source/runtime measurements or user direction require a change.

## Downloads and shared acceleration

The user-facing setting is one shared **Download Acceleration** toggle under Settings → Downloads. It controls two separate engine-specific behaviors:
- Regular HTTP/HTTPS: when enabled, use bounded parallel HTTP Range segments only when the server supports byte ranges and response validators/lengths permit safe assembly. If unsupported or unsafe, transparently use a single stream. When disabled, use a single stream.
- Torrent: when enabled, raise bounded peer/connection and piece-transfer concurrency within safe engine/device limits. When disabled, use conservative/default concurrency.

Do not hard-code aggressive concurrency. Choose defaults and upper bounds from measurements. Kotlin owns Android destination selection, notifications, SAF/MediaStore publication, and lifecycle. Rust owns regular HTTP transfer processing. Keep torrent behavior behind its own contract and do not duplicate piece scheduling in the HTTP downloader.

## Media

Web-page media playback and media-session controls remain with Chromium/Cefrium. Rust may process manifests, playlists, or stream metadata where required by a concrete feature. Do not silently add stream extraction, DRM circumvention, or a second playback engine. A standalone player is outside current scope unless separately approved.

## Tor

Tor is deferred and excluded from the current implementation pass at the user's direction on 2026-12-24. Do not add Orbot integration, bundled daemon, Arti dependency, Tor settings, or Tor routing code now. Earlier direction identified Rust/Arti and per-profile Tor routing, but this work is postponed. Keep profile network policy modular without implementing speculative Tor abstractions.

## Repository reset policy

The repository currently contains one Android application module (:app), Kotlin source, XML layouts, Cefrium 0.23.0, and libtorrent4j 2.1.0-39. Existing source includes browser shell/session integration, tabs, profiles, permissions, history/bookmarks, privacy controls, Cefrium downloads, torrent transfers, media-session integration, and split view. These are source-level implementations; final compilation/runtime verification was deferred.

The repository initially had no Rust source or native bridge. A Cargo workspace/core scaffold has since been added. The shared bridge decision is now direct JNI, matching StreamPortal; Arcane's JNI source, Android native build integration, and Kotlin call path remain pending.

Audit existing Kotlin implementations subsystem by subsystem:
1. Retain code that satisfies revised ownership, profile-isolation, lifecycle, and performance rules.
2. Rewrite code that crosses the new Kotlin/Rust boundary incorrectly.
3. Do not delete working feature behavior merely to make the tree look new.
4. Do not treat old source-level completion as verified functionality.
5. Keep source, ADRs, architecture, roadmap, and changelog synchronized.

## Build and verification policy

Do not run builds or tests during implementation. After all implementation stages are complete, perform the consolidated Android/Rust build, ABI/package, integration, lifecycle, privacy, security, performance, and device verification pass. Keep exact verification status visible in the roadmap.
