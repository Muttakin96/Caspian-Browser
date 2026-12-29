# Caspian Browser Architecture

**Status:** Revised Kotlin + Rust + direct-JNI architecture and Stages 1–7 source implementation/audits are substantially complete. Cefrium 0.24.0 remains the selected Chromium integration behind the engine-neutral adapter. Stage 8 consolidated build, runtime, security, compatibility and performance verification has not yet been performed. No builds or tests have been run.

## Goals and constraints

- Android-first browser; future platforms are outside current implementation scope.
- High performance, predictable memory use, low idle CPU/battery use, and bounded background work.
- Kotlin owns Android UI/platform lifecycle; Rust owns performance-sensitive networking and processing.
- Native Android Views/XML only. Jetpack Compose is excluded.
- Browser-engine APIs stay behind an application-owned adapter.
- Complete isolation between user-created browser profiles.
- Minimal modules and abstractions; split components only where ownership, lifecycle, security, or measured performance justifies them.
- Premium-minimal Caspian identity with refined, responsive, restrained animations. Respect reduced-motion/accessibility settings and avoid expensive continuous effects.

## Technology ownership

### Kotlin / Android

Kotlin owns Android entry points, Activities/Services, notifications, permissions, SAF/MediaStore, lifecycle, native Views/XML UI, Settings, tabs, tab ordering/selection, split-window presentation, profile registry, browser-session orchestration, browser-engine adapter, user consent, and Android-facing persistence/coordination.

### Rust core

Rust is a required part of the architecture. It owns platform-independent, performance-sensitive work where it provides a concrete benefit:
- HTTP/HTTPS networking for Caspian-owned transfer features.
- Regular download transfer processing, including optional segmented HTTP Range downloads, bounded concurrency, safe assembly, cancellation, pause/resume coordination, and single-stream fallback.
- Reusable network utilities and transfer primitives.
- Media/stream manifest and playlist processing where required by an approved feature.
- Other CPU-/I/O-intensive processing only where profiling justifies native implementation.

Rust must not duplicate stable Android or browser-engine capabilities. Each subsystem needs a narrow Kotlin-facing contract, explicit ownership, bounded workers/buffers, cancellation, structured errors/events, and deterministic cleanup.

### Initial Rust scaffold

A root Cargo workspace contains three crates:
- `caspian-core`: platform-independent profile/operation identities, typed errors, cooperative cancellation, request/result/event contracts, progress snapshots, and native API identity constants.
- `caspian-net`: reusable asynchronous HTTP transport primitives, depending on `caspian-core`; it has no Android dependency, cookie jar, credential store, or response cache.
- `caspian-jni`: Android shared-library crate (`cdylib`) containing only thin JNI exports and depending on `caspian-core`.

The current JNI bootstrap exposes a version and core-name handshake. Kotlin validates both before marking the native core available. The Rust core defines reusable operation request, result, event, progress-snapshot, and cancellation contracts. `caspian-net` now provides a source-level HTTP GET/HEAD transport primitive with HTTP/HTTPS-only URL validation, bounded headers with automatic redirects disabled (Kotlin resolves a bounded redirect chain), a 15-second connect timeout, a 60-second response-header deadline, a 30-second body inactivity timeout, default TLS certificate verification, and asynchronous response streaming. Cancellation is polled at 100-millisecond intervals while awaiting response headers or body chunks, so in-flight async reads can be dropped promptly. The caller supplies the Tokio runtime; this crate does not create or own one. It rejects URL credentials and ordinary caller-supplied Cookie/Authorization headers, stores no cookies or credentials, and exposes no Android APIs. The JNI boundary carries an optional request-scoped Cookie value separately; the Kotlin coordinator uses this transport for eligible HTTP(S) GET browser downloads.

### Browser engine

Cefrium 0.24.0 is the pinned Chromium integration, not the architecture itself. The SDK and matching Gradle plugin are updated together to 0.24.0. Keep the selected version behind the engine-neutral adapter. Chromium remains responsible for rendering and normal web-page execution; Rust does not replace the browser engine. Cefrium-specific types and lifecycle assumptions must not leak into browser-domain, profile, Rust-core, or UI code.

Cefrium is pre-1.0. Existing adapter assumptions require compile/runtime verification after the revised foundation is in place. Future engine changes require evaluation of capability, compatibility, performance, security, licensing, and maintenance.

### Torrent engine

The current source uses libtorrent4j 2.1.0-39 with Android native artifacts. Preserve it initially behind an Caspian-owned torrent contract. Do not replace it with a Rust torrent engine unless measured evidence demonstrates a material benefit in performance, reliability, package size, maintenance, or profile isolation. Torrent acceleration adjusts peer/connection and piece-transfer concurrency through the torrent engine; it does not reuse HTTP segmentation.

## Kotlin–Rust boundary

The shared Kotlin–Rust bridge standard is **direct JNI**. This is the same bridge technology already implemented by StreamPortal. Do not introduce UniFFI or a second binding framework in Caspian Browser.

The Kotlin bridge lives in `com.revivelabs.caspianbrowser.nativecore.NativeCoreBridge`. It loads `caspian_jni` once and declares static native methods for API version and core identity. The matching Rust exports use the JNI-mangled class/method names. `NativeCoreRuntime` performs the compatibility handshake on a short-lived background thread during Application startup; it does not block the main thread. A failed load or incompatible API is logged and leaves native availability false, without preventing the existing browser shell from starting.

Gradle's `:app:preBuild` depends on `:app:buildRustAndroid`. That task invokes pinned cargo-ndk 3.5.4 for arm64-v8a, armeabi-v7a, and x86_64, writing shared libraries into the app's generated `src/main/jniLibs` directory for Android packaging. The Rust compiler is pinned by `rust-toolchain.toml`; the Android NDK remains an installed SDK prerequisite. Generated libraries are not committed.

The native resource lifetime is now explicit. The Rust JNI layer lazily creates one process-wide Tokio runtime (two workers) and one reusable HTTP transport through OnceLock; they are intentionally process-lifetime resources, not Activity- or profile-owned resources. Kotlin's CaspianApplication owns the process-scoped NativeHttpDownloadManager, whose transfer and segment executors have fixed worker/queue bounds and 30-second idle keep-alive. Each opened JNI response has an explicit native handle and deterministic close; profile deletion and private-context teardown close admission, cancel owned operations, and await their drain before clearing owned checkpoints. A failed drain leaves the relevant context blocked/closed. Process termination is handled by Android; normal-profile checkpoints and download history support recovery, while private state remains ephemeral. No artificial Activity shutdown or global native-runtime reset API is added. If a future native subsystem has a shorter lifetime or requires in-process restart, define an explicit owner and shutdown contract before adding it.

Operation contract:
- Every profile-scoped request carries explicit ProfileId and OperationId in an OperationRequest; it also carries its input and a shared cancellation token.
- The final OperationResult returns the same profile and operation identities with a typed success or CoreError failure.
- OperationEvent carries those identities for progress snapshots and terminal notifications. Progress reports completed units and an optional total; it is a snapshot, not a delta.
- Cancellation is cooperative and idempotent. Workers check the shared token at safe interruption points; cancellation does not forcibly interrupt unsafe I/O or memory operations.
- Progress producers retain/coalesce the latest snapshot instead of queueing every chunk update. JNI delivery must be bounded and must not call the UI for every transfer chunk.

Boundary requirements for subsequent native APIs:
- Kotlin owns profile authorization and observer attachment/detachment.
- Rust never owns Android Views, Activities, Context objects, or UI state.
- Cancellation and completion are idempotent; events correlate to operation and profile.
- No callbacks into destroyed Activities, unbounded queues, busy polling, or per-chunk UI callbacks.
- Bound worker counts, pending work, buffers, and concurrent transfers per subsystem. Select numeric limits from workload/device measurements rather than adding a generic worker pool or arbitrary global limit now.
- Stable app-level error categories; native implementation errors do not leak into UI.
- The `caspian-net` transport uses Rustls with its default trust roots; compatibility with Android user-installed certificates and Android proxy policy remains unverified. The JNI layer lazily creates one process-wide Tokio multi-thread runtime on the first native HTTP request, with two worker threads, and reuses one HTTP client. Response reads have a 30-second body inactivity deadline. Cancellation is available by profile/operation identity while response headers are pending and by native handle after the response opens. This source-level behavior still requires runtime verification. Eligible GET browser downloads use a request-scoped in-memory Cookie header retrieved from the exact originating Cefrium profile; Kotlin resolves redirects explicitly and refreshes URL-scoped cookies for each hop. Rust has no cookie jar or credential store. Basic/Digest authentication, client certificates and Chromium-only auth state are not bridged and remain on Cefrium.
- Rust cannot read another profile's storage, credentials, cache, or transfer state through a caller-supplied path.
- Paths and output destinations are validated by their owning layer.

## Profile isolation

Profiles are independent browser identities, not visual presets. Each normal profile has a stable opaque ID and isolated browser-engine context, cookies, cache, local storage, IndexedDB, service workers, permissions, history, bookmarks, preferences, network policy, transfer ownership, and Rust-side temporary state.

Every Rust request must carry a profile identity and be authorized against Kotlin's profile registry. Rust must not infer a profile from the active tab or use a mutable global current-profile value. Profile deletion must stop/reject new work, cancel or finish owned operations according to policy, clear profile-owned Rust state, then remove browser/app storage. Cross-profile sharing is prohibited unless explicitly requested and documented.

Private browsing is ephemeral and must not write persistent history, cookies, profile metadata, or Rust transfer metadata. Explicitly saved downloads may remain in the user-selected destination; temporary private transfer state is discarded when the private context ends. Private-context source ownership and persistence behavior have been audited; runtime isolation and process-death behavior remain Stage 8 verification.

## Tabs and split window

Use one shared tab collection. Split view displays two entries from that collection; it does not create a separate tab universe or duplicate tab records. Each tab retains its owning profile and independent navigation/session state. Focus determines which tab receives shared address/navigation controls. Split presentation is Kotlin-owned.

Existing source uses a two-live-browser-instance budget and disables split view while private tabs exist. Treat this as the current resource-policy candidate; preserve unless source/runtime measurements or user direction require a change.

## Downloads and shared acceleration

The user-facing setting is one shared **Download Acceleration** toggle under Settings → Downloads. It controls two separate engine-specific behaviors:
- Regular HTTP/HTTPS: when enabled, use bounded parallel HTTP Range segments only when the server supports byte ranges and response validators/lengths permit safe assembly. If unsupported or unsafe, transparently use a single stream. When disabled, use a single stream.
- Torrent: when enabled, raise bounded peer/connection and piece-transfer concurrency within safe engine/device limits. When disabled, use conservative/default concurrency.

Do not hard-code aggressive concurrency. Choose defaults and upper bounds from measurements. Kotlin owns Android destination selection, notifications, SAF/MediaStore publication, and lifecycle. Rust owns regular HTTP transfer processing. Keep torrent behavior behind its own contract and do not duplicate piece scheduling in the HTTP downloader.
Source integration status (2026-12-26): The native manager is connected to the existing download coordinator and list/actions for eligible GET requests. Kotlin retains destination consent, staging, profile/private lifecycle, records and publication; Rust performs the HTTP transfer. Normal single-stream checkpoints and segmented completed-batch checkpoints use atomic, profile/operation-scoped metadata with no cookies or authentication values. Segmented resume requests only missing ranges using the saved final URL, segment size and validator. Normal-profile native history is persisted in atomic per-record files on state transitions; private records/checkpoints remain memory-only. Native failures and unsupported Range behavior fall back to Cefrium while the original callback is available. This is source-only integration; builds, device behavior, performance, Android trust-store/proxy handling and process-death races remain unverified.

## Media

Web-page media playback and media-session controls remain with Chromium/Cefrium. Rust may process manifests, playlists, or stream metadata where required by a concrete feature. Do not silently add stream extraction, DRM circumvention, or a second playback engine. A standalone player is outside current scope unless separately approved.

## Tor

Tor is deferred and excluded from the current implementation pass at the user's direction on 2026-12-24. Do not add Orbot integration, bundled daemon, Arti dependency, Tor settings, or Tor routing code now. Earlier direction identified Rust/Arti and per-profile Tor routing, but this work is postponed. Keep profile network policy modular without implementing speculative Tor abstractions.

## Repository reset policy

The repository contains one Android application module (:app), Kotlin source, XML layouts, Cefrium 0.24.0, Rust core/network/JNI crates, and libtorrent4j 2.1.0-39. Browser shell/session integration, tabs, profiles, permissions, history/bookmarks, privacy controls, native regular downloads, torrent transfers, media-session integration, and split view are implemented at source level. Bounded Stages 1–7 source audits are complete; final compilation/runtime verification remains Stage 8.

The shared bridge decision is direct JNI, matching StreamPortal. The JNI layer exposes HTTP GET/HEAD response streaming, status/final-URL metadata, request-scoped Cookie and Range/If-Range inputs, operation cancellation, and deterministic handle close. The process-level Tokio runtime and reusable HTTP client are initialized only on the first native HTTP request. Eligible HTTP(S) GET browser downloads are connected through the coordinator; POST/non-GET requests and unsafe/native-failure cases remain on Cefrium. Android trust-store/proxy integration and Stage 8 cross-profile/runtime verification remain open.

## Build and verification policy

Do not run builds or tests during implementation. After all implementation stages are complete, perform the consolidated Android/Rust build, ABI/package, integration, lifecycle, privacy, security, performance, and device verification pass. Keep exact verification status visible in the roadmap.