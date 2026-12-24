# Arcane Browser implementation roadmap

**Reset status:** The architecture has been corrected to make Rust a first-class part of the project. The platform-independent Rust core, direct JNI bootstrap, Kotlin bridge, and Gradle cargo-ndk source integration now exist. Existing source remains a reuse candidate, not automatically accepted as compliant. Do not delete existing feature code before auditing its behavior and dependencies.

A stage is complete only when implementation, documentation, and verification criteria are complete. As requested, do not run builds or tests until every implementation stage is finished. Source-level checkmarks do not imply build or runtime verification.

## Stage 0 — Architecture reset and source audit
**Status: Documentation reset and initial Rust scaffold started; source audit in progress**

- [x] Restore Kotlin/native Views/XML + Rust core + Cefrium adapter technology split.
- [x] Record strict profile isolation across Kotlin and Rust.
- [x] Record one shared tab collection for normal and split-window browsing.
- [x] Record one shared Download Acceleration setting with separate HTTP/torrent behavior.
- [x] Defer Tor completely for this implementation pass.
- [x] Add root Cargo workspace and minimal rust/arcane-core crate.
- [x] Add validated profile/operation identities, typed core errors, and cooperative cancellation primitive.
- [ ] Audit all existing source files and classify each as retain, adapt, rewrite, or remove.
- [ ] Map existing feature behavior and persistence before changing implementations.
- [x] Select direct JNI as the shared Kotlin–Rust bridge standard, matching StreamPortal; do not introduce UniFFI.
- [x] Define initial crate boundary, supported Android ABIs, pinned Rust toolchain, cargo-ndk integration, and generated library packaging.
- [ ] Complete full build/dependency/license and CI documentation audit.

## Stage 1 — Rust foundation and Kotlin boundary
**Status: JNI bootstrap and native build path implemented in source; build/runtime verification deferred**

- [x] Establish initial Rust workspace and platform-independent core crate.
- [x] Define explicit profile and operation identities.
- [x] Define typed core error categories and cooperative cancellation.
- [x] Add pinned Rust toolchain and Android native build integration through cargo-ndk.
- [x] Add a minimal direct JNI bootstrap crate and Kotlin-to-Rust compatibility handshake.
- [x] Load and check the native library asynchronously from Application startup.
- [x] Define profile-bound operation request/result/event contracts, progress snapshots, and idempotent cooperative cancellation.
- [x] Set the bounded-work policy: coalesce progress snapshots, avoid generic queues/pools, and set numeric worker/buffer limits per subsystem from measurements.
- [x] Define process-level native runtime ownership: lazily initialize one two-worker Tokio runtime on first HTTP use; reuse it for native HTTP operations. Process teardown owns final runtime destruction.
- [x] Add native HTTP operation handles with profile/operation identity, response metadata, streaming reads, cancellation, panic containment at JNI exports, and explicit close.
- [ ] Define broader native subsystem shutdown, callback/event delivery, and error propagation beyond the initial HTTP stream API.
- [x] Add initial JNI HTTP operation entry points and native stream-handle lifecycle; broader transfer management and media processing remain in their planned stages.
- [ ] Build and verify all configured Android ABIs during Stage 10.

## Stage 2 — Android shell and browser-engine boundary
**Status: Existing source candidate; revised audit and integration pending**

- [ ] Audit and retain/adapt the Kotlin native Views/XML shell.
- [ ] Keep Jetpack Compose excluded.
- [ ] Audit Cefrium 0.23.0 adapter against resolved artifact/API; keep Cefrium types inside adapter.
- [ ] Preserve engine-neutral browser contract and isolate experimental Cefrium lifecycle APIs.
- [ ] Re-establish Activity/process lifecycle, renderer recovery, permissions, and surface attachment without stale Activity references.
- [ ] Re-verify two-live-browser resource budget and private-context keeper behavior.

## Stage 3 — Profiles, tabs, and isolation
**Status: Existing source candidate; revised cross-language isolation pending**

- [ ] Implement stable opaque profile IDs and Kotlin-owned profile registry.
- [ ] Enforce profile ownership on every browser session, Rust request, transfer, cache, and temporary file.
- [ ] Isolate browser storage, cookies, cache, service workers, permissions, history, bookmarks, and preferences per profile.
- [ ] Prevent Rust from using a mutable global active-profile value.
- [ ] Implement safe profile deletion: stop/reject work, settle/cancel profile operations, clear Rust-owned state, then remove browser/app data.
- [ ] Keep private browsing ephemeral and out of persistent profile/Rust metadata.
- [ ] Use one shared tab collection; split view displays two tabs from it and preserves each tab's profile identity.
- [ ] Preserve normal/private tab behavior only after source and lifecycle audit.

## Stage 4 — Core browsing and user experience
**Status: Existing source candidate; rewrite/reuse audit pending**

- [ ] Address/search resolution and per-profile search provider settings.
- [ ] Back, forward, reload, stop, progress, and error handling.
- [ ] Bookmarks and profile-scoped history; private visits excluded.
- [ ] Premium-minimal Arcane visual direction, profile customization, and native XML settings.
- [ ] Refined responsive animations; respect reduced-motion settings and avoid animating expensive browser surfaces.
- [ ] Tab overview, tab actions, shared tab collection, and split-window presentation.
- [ ] Maintain accessible touch targets, keyboard/focus behavior, and compact familiar browser controls.

## Stage 5 — Rust networking core
**Status: Asynchronous HTTP transport and initial JNI streaming API implemented in source; integration and runtime/platform verification pending**

- [x] Define the initial Rust HTTP request contract with explicit profile and operation identity.
- [x] Add asynchronous HTTP GET/HEAD execution with bounded redirects, URL/header validation, a 15-second connect timeout, a 60-second response-header deadline, and a 30-second body inactivity timeout.
- [x] Make response streaming cancellable while awaiting network data; poll the shared cancellation token at 100-millisecond intervals.
- [x] Define bounded Tokio runtime ownership in JNI: one lazily initialized process-level runtime with two worker threads; the transport crate remains runtime-agnostic.
- [x] Keep TLS certificate verification enabled by default; reject URL credentials and caller-supplied Cookie/Authorization headers; do not persist cookies, credentials, or response cache.
- [ ] Verify Android trust-store/user-certificate and proxy-policy compatibility; define profile-scoped cookies/authentication before supporting authenticated browser downloads.
- [ ] Prevent cross-profile cookie, credential, cache, and temporary-file access.
- [x] Expose HTTP GET/HEAD through JNI with explicit profile/operation identity, response status/final URL, chunk reads, cancellation by identity while opening and by handle after opening, and explicit close.
- [ ] Add structured progress events with throttling/coalescing; do not add per-chunk UI callbacks.
- [ ] Implement transfer-level cancellation, pause/resume boundaries, retry policy, and deterministic cleanup.
- [ ] Keep browser page networking inside Chromium unless an approved engine interception feature explicitly routes it through an approved policy.

## Stage 6 — Downloads and shared acceleration
**Status: Existing Kotlin/Cefrium download source and torrent source are audit candidates; Rust transfer engine not implemented**

- [ ] Move regular HTTP/HTTPS transfer processing into Rust behind the Kotlin contract.
- [ ] Preserve default Downloads/Arcane Browser publishing and per-download SAF destination selection in Kotlin.
- [ ] Implement single-stream HTTP transfer as the safe baseline.
- [ ] Add optional segmented HTTP Range downloading with bounded parallel requests, validator/length checks, safe assembly, and automatic single-stream fallback.
- [ ] Add one shared **Download Acceleration** toggle in Settings → Downloads.
- [ ] When enabled, tune HTTP segment concurrency and torrent peer/connection/piece concurrency independently through their respective engines.
- [ ] When disabled, use single-stream regular downloads and conservative/default torrent concurrency.
- [ ] Preserve pause/resume/cancel, process-death recovery, staging cleanup, private-download rules, and profile ownership.
- [ ] Keep torrent implementation behind an Arcane contract; retain libtorrent4j unless measured evidence justifies replacement with Rust.
- [ ] Do not duplicate torrent piece scheduling with the HTTP segment downloader.

## Stage 7 — Media and torrent transfers
**Status: Existing source candidate; final verification deferred**

- [ ] Keep browser page playback and Android media-session integration inside Chromium/Cefrium.
- [ ] Use Rust for media/stream manifest and playlist processing where required; do not silently add a second player or stream-extraction behavior.
- [ ] Audit and retain/adapt libtorrent4j integration, native ABI packaging, torrent store, fast-resume, and background scheduling.
- [ ] Keep torrent engine state and native handles behind the torrent contract.
- [ ] Preserve magnet and .torrent ingestion, folder-preserving publishing, and pause/resume/remove behavior.
- [ ] Preserve seeding disabled by default; if enabled, stop at first enabled ratio/time limit (defaults ratio 1.0 and 60 minutes; at least one limit enabled).
- [ ] Keep Android background execution bounded and compliant; do not promise indefinite background execution.

## Stage 8 — Privacy, permissions, and content control
**Status: Existing source candidate; revised profile-bound audit pending**

- [ ] Audit per-profile website permissions and Android runtime prerequisites.
- [ ] Audit EasyList/EasyPrivacy loading and profile-specific protection exceptions.
- [ ] Preserve private-session-only permission and protection decisions.
- [ ] Preserve normal-profile site-data inventory and cookie metadata-only inspection; never expose cookie values.
- [ ] Keep private site data out of persistent inventory and provide whole-session clearing only.
- [ ] Review network paths, DNS, redirects, downloads, media processing, and background jobs for profile isolation/privacy leakage.
- [ ] Do not add Arti, Orbot, a bundled daemon, Tor settings, or Tor-specific code in this reset.

## Stage 9 — Advanced browsing and customization
**Status: Existing source candidate; revised integration pending**

- [ ] Audit and retain split view using the shared tab collection.
- [ ] Preserve per-tab profile identity and independent navigation in both panes.
- [ ] Audit tab reordering, close-other-tabs, and split-pair persistence.
- [ ] Preserve per-profile appearance and toolbar customization.
- [ ] Complete premium motion polish without transforming Chromium surfaces or adding continuous effects.

## Stage 10 — Consolidated verification and release
**Status: Not started; intentionally blocked until all implementation stages are complete**

- [ ] Build verification for Android and Rust toolchains/ABIs.
- [ ] Browser-engine integration, process lifecycle, Activity recreation, and renderer recovery.
- [ ] Profile isolation across cookies, storage, history, permissions, Rust networking, downloads, temporary files, and deletion.
- [ ] Regular download cases: single stream, segmented range, unsupported range, invalid/missing validators, changed content, cancellation, pause/resume, disk-full, and publication failure.
- [ ] Torrent cases: magnet/file ingestion, peer concurrency, acceleration on/off, fast-resume, seeding limits, publication, and Android background restrictions.
- [ ] Media-session and playlist/stream processing verification.
- [ ] Split-window navigation, lifecycle, renderer failure, and memory verification.
- [ ] Security/privacy and network-leak review; dependency/license review; supported-device compatibility.
- [ ] CPU, RAM, startup, transfer throughput, thermal, and battery profiling.
- [ ] Update completion statuses from observed results, not source presence alone.

## Working rules

- Inspect exact source before every implementation change.
- Prefer one consolidated, carefully scoped implementation pass over many small patches.
- Preserve established behavior unless the revised architecture requires a change; explain why.
- Use direct JNI as the shared Kotlin–Rust bridge standard across projects; do not substitute UniFFI without explicit approval.
- Keep source, ADRs, architecture, roadmap, and changelog synchronized.
- Do not run builds or tests until Stage 10.
- Do not mark a feature complete based only on source implementation.
