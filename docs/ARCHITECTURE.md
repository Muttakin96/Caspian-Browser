# Arcane Browser Architecture

**Status:** Architectural reset in progress. The current Kotlin/Cefrium implementation is a legacy implementation baseline and candidate source for selective reuse. It is not considered compliant with the revised architecture until audited and rewritten or explicitly retained. No Rust source, Cargo workspace, Rust toolchain configuration, or Kotlin–Rust bridge is currently present in the repository. No builds or tests have been run.

## Product and engineering goals

- Android-first browser, with possible future platform expansion kept out of the current implementation scope.
- High performance, predictable memory use, low idle CPU/battery use, and bounded background work.
- Kotlin owns Android UI and platform lifecycle; Rust owns performance-sensitive networking and processing.
- Native Android Views/XML only. Jetpack Compose is excluded.
- Browser-engine APIs stay behind an application-owned adapter.
- Complete isolation between user-created browser profiles, including storage and network policy.
- Minimal modules and abstractions: split components only where ownership, lifecycle, security, or measurable performance justifies them.
- Premium-minimal Arcane visual identity with refined, responsive, restrained animations. Respect Android reduced-motion/accessibility settings and avoid expensive continuous effects.

## Technology ownership

### Kotlin / Android

Kotlin owns:
- Android application entry points, Activities, Services, notifications, permissions, SAF/MediaStore, and OS lifecycle.
- Native Views/XML UI, navigation shell, Settings, dialogs, accessibility, and motion.
- Tab collection, tab ordering/selection, split-window presentation, and tab-to-profile association.
- Profile registry and user-facing profile management.
- Browser session orchestration and the browser-engine adapter boundary.
- Android-facing persistence and coordination where platform APIs are required.
- User consent, permission prompts, and presentation of network/download/media state.

### Rust core

Rust is a required part of the application architecture, not an optional future experiment. It owns performance-sensitive, platform-independent work where Rust provides a concrete benefit:
- HTTP/HTTPS networking used by Arcane-owned transfer features.
- The regular-download transfer engine, including optional segmented HTTP Range downloads, bounded concurrency, integrity/length checks, safe writes, cancellation, pause/resume coordination, and single-stream fallback.
- Network utilities and shared transfer primitives that can be reused without coupling browser UI to the networking implementation.
- Media/stream processing and playlist parsing/processing. Web-page playback itself remains in the browser engine unless a separately approved player feature is designed.
- CPU-/I/O-intensive processing that benefits from explicit ownership, bounded workers, and memory-safe native code.

Rust must not be introduced merely to duplicate a stable Android or browser-engine capability. Every Rust subsystem needs a clear Kotlin-facing contract, bounded resource policy, cancellation semantics, error mapping, and lifecycle owner.

### Browser engine

Cefrium 0.23.0 is the current initial Chromium integration candidate. Keep it behind an engine-neutral adapter. Cefrium/Chromium remains responsible for rendering and normal web-page execution; do not move browser rendering or the browser engine into Rust.

Cefrium is pre-1.0 and its APIs may change. Existing adapter code and documented API assumptions require compile/runtime verification after the revised foundation is in place. Do not leak Cefrium types into browser-domain, profile, Rust-core, or UI code.

### Torrent engine

The current source uses libtorrent4j 2.1.0-39 with Android native artifacts. This is an existing implementation, not proof that a Rust torrent engine is required. Preserve it as the initial torrent-engine candidate behind an Arcane-owned torrent contract. Do not replace it with a Rust BitTorrent implementation unless a measured comparison demonstrates a material benefit in performance, reliability, package size, maintenance, or profile isolation. The shared acceleration control may adjust torrent peer/connection and piece-transfer concurrency through the chosen engine.

## Kotlin–Rust boundary

The Rust core must be isolated behind a small, versioned interface. Kotlin passes immutable request/configuration values and receives structured events/results; Rust must not own Android Views, Activities, Context objects, or UI state.

The exact Android binding technology (JNI/C ABI, UniFFI, or another supported bridge) is an implementation decision for the Rust foundation stage. Select it only after a small Android integration spike compares build/toolchain complexity, API safety, callback/cancellation behavior, binary size, and maintenance. Do not create a broad generated API or expose Rust implementation types directly.

Boundary requirements:
- Explicit profile ID and operation ID on every profile-scoped request.
- Cancellation and completion are idempotent.
- Events are correlated to the originating operation and profile.
- No callbacks into destroyed Activities; Kotlin owns observer attachment and detachment.
- No unbounded queues, polling loops, or per-chunk UI callbacks.
- Bounded worker counts, buffers, and concurrent transfers.
- Rust errors map to stable app-level error categories; raw native errors do not leak into UI.
- Rust never reads another profile's storage or credentials through a caller-supplied path.
- All filesystem paths and output destinations are validated by the owning layer.

## Profile isolation

Profiles are independent browser identities, not merely visual presets. Each normal profile has a stable opaque ID and isolated:
- Browser-engine profile/context, cookies, cache, local storage, IndexedDB, service workers, permissions, history, bookmarks, and profile-specific preferences.
- Network policy, proxy/routing policy, transfer ownership, and profile-scoped credentials or authentication state.
- Rust-side state, caches, request queues, temporary files, and transfer metadata.

Every Rust request must carry a profile identity and be authorized against a Kotlin-owned profile registry. Rust must not infer a profile from the active tab or use a mutable global “current profile”. Profile deletion must stop or reject new work, cancel or finish owned operations according to policy, clear profile-owned Rust state, then remove browser/app storage. Cross-profile sharing is prohibited unless the user explicitly requests a shared resource and the design records that exception.

Private browsing is a separate ephemeral context. It must not write persistent history, cookies, profile metadata, or Rust transfer metadata. Explicitly saved downloads may remain in the user-selected destination; temporary private transfer state is discarded when the private context ends. The existing private-context behavior requires re-audit against the revised ownership model.

## Tabs and split window

Use one shared tab collection. Split view displays two entries from that collection; it does not create a separate tab universe or duplicate tab records. Each tab retains its owning profile and independent navigation/session state. Focus determines which tab receives shared address/navigation controls. Split rendering is a presentation concern owned by Kotlin.

Existing source uses a two-live-browser-instance budget and makes split view unavailable while private tabs exist. Treat that as the current resource policy candidate, not an unchangeable architectural rule; preserve it unless source/runtime measurements show it is incorrect or the user changes it.

## Downloads and acceleration

The user-facing setting is one shared **Download Acceleration** toggle under Settings → Downloads. It independently configures two engine-specific behaviors under one control:
- Regular HTTP/HTTPS: when enabled, use bounded parallel HTTP Range segments only when the server advertises/accepts byte ranges and the response validators/lengths allow safe assembly. If unsupported or unsafe, transparently use one stream. When disabled, use a single stream.
- Torrent: when enabled, raise bounded peer/connection and piece-transfer concurrency within safe engine/device limits. When disabled, use conservative default concurrency. Torrent piece-based transfer is not to be reimplemented as HTTP segmentation.

Do not hard-code aggressive concurrency. Defaults and upper bounds must be selected from measurements and exposed only if a later user-facing advanced control is approved. Avoid duplicate download stacks: Kotlin owns Android destination selection, notifications, SAF/MediaStore publication, and lifecycle; Rust owns regular HTTP transfer processing. The existing libtorrent4j subsystem remains isolated behind the torrent contract pending comparative evaluation.

## Media

Web-page media playback and media-session controls remain with Chromium/Cefrium. Rust may process media metadata, playlist formats, stream manifests, or transfer-related data where this is a concrete feature requirement. Do not silently introduce stream extraction, DRM circumvention, or a second playback engine. A standalone player is outside the current scope unless separately approved.

## Tor

Tor is **deferred and excluded from the current implementation pass** at the user's direction on 2026-12-24. No Orbot integration, bundled daemon, Arti dependency, Tor settings, or Tor routing code should be added now. The earlier architectural direction identified Rust/Arti and per-profile Tor routing, but that work is postponed. Keep profile network policy modular enough that Tor can be designed later; do not implement speculative Tor abstractions now.

## Current repository baseline and reset policy

The repository currently contains one Android application module (:app), Kotlin source, XML layouts, Cefrium 0.23.0, and libtorrent4j 2.1.0-39. The current source includes browser shell/session integration, tabs, profiles, permissions, history/bookmarks, privacy controls, regular downloads, torrent transfers, media-session integration, and split view. These are source-level implementations whose final compilation/runtime verification has been deferred.

The repository currently has no Rust source files, Cargo workspace, Rust build integration, JNI bridge, or UniFFI setup. The revised work must add Rust deliberately from the foundation. Existing Kotlin implementations are to be audited subsystem by subsystem:
1. Retain only code that satisfies the revised ownership, profile-isolation, lifecycle, and performance rules.
2. Rewrite code that crosses the new Kotlin/Rust ownership boundary incorrectly.
3. Do not delete working feature behavior merely to make the tree look new.
4. Do not claim old source-level completion as verified functionality.
5. Keep documentation and decisions synchronized with each implementation pass.

## Build and verification policy

No builds or tests during the implementation stages. After all planned implementation is complete, perform the consolidated build, ABI/package, integration, lifecycle, privacy, security, performance, and device verification pass. Keep exact verification status visible in the roadmap.
