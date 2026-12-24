# Arcane Browser implementation roadmap

**Reset status:** The architecture and implementation plan are being rewritten to make Rust a first-class part of the project. Existing source is a reuse candidate, not automatically accepted as the final implementation. Do not delete existing feature code before auditing its behavior and dependencies.

A stage is complete only when source, documentation, and its defined verification criteria are complete. As previously requested, do not run builds or tests until every implementation stage is finished.

## Stage 0 — Architecture reset and source audit
**Status: Documentation reset started; source audit pending**

- [x] Restore the intended technology split: Kotlin/native Views/XML, Rust core, Cefrium browser-engine adapter.
- [x] Record strict profile isolation across Kotlin and Rust.
- [x] Record shared tab collection and split-window ownership.
- [x] Record the single shared Download Acceleration setting and its separate HTTP/torrent semantics.
- [x] Defer Tor completely for the current implementation pass.
- [ ] Audit all existing source files and classify each as retain, adapt, rewrite, or remove.
- [ ] Map existing feature behavior and persistence before changing implementations.
- [ ] Select Kotlin–Rust binding technology through a small documented comparison/spike; do not guess.
- [ ] Define Rust workspace/crate boundaries, Android ABIs, toolchain, build integration, and reproducible developer workflow.
- [ ] Update architecture diagrams, ADRs, third-party notices, and build instructions.

## Stage 1 — Rust foundation and Kotlin boundary
**Status: Planned**

- [ ] Add a reproducible Rust workspace and pinned toolchain.
- [ ] Add Android native build integration for the supported ABIs.
- [ ] Implement the selected narrow Kotlin–Rust bridge.
- [ ] Define stable request/result/error/event contracts, operation IDs, profile IDs, and cancellation.
- [ ] Add bounded worker/executor policy; avoid busy polling and unbounded queues.
- [ ] Add a minimal native smoke path only after all implementation stages are complete; no build/test now.
- [ ] Document memory ownership, threading, shutdown, panic containment, and error propagation.

## Stage 2 — Android shell and browser-engine boundary
**Status: Existing source candidate; revised audit and integration pending**

- [ ] Audit and retain/adapt the Kotlin native Views/XML shell.
- [ ] Keep Jetpack Compose excluded.
- [ ] Audit the Cefrium 0.23.0 adapter against the current artifact/API; keep all Cefrium types inside the adapter.
- [ ] Preserve an engine-neutral browser contract and isolate experimental Cefrium lifecycle APIs.
- [ ] Re-establish Activity/process lifecycle, renderer recovery, permissions, and surface attachment without stale Activity references.
- [ ] Re-verify the two-live-browser resource budget and private-context keeper behavior before retaining them.

## Stage 3 — Profiles, tabs, and isolation
**Status: Existing source candidate; revised cross-language isolation pending**

- [ ] Implement stable opaque profile IDs and a Kotlin-owned profile registry.
- [ ] Enforce profile ownership on every browser session, Rust request, transfer, cache, and temporary file.
- [ ] Isolate browser storage, cookies, cache, service workers, permissions, history, bookmarks, and preferences per profile.
- [ ] Prevent Rust from using a mutable global active-profile value.
- [ ] Implement safe profile deletion: stop/reject work, settle/cancel profile operations, clear Rust-owned state, then remove browser/app data.
- [ ] Keep private browsing ephemeral and out of persistent profile and Rust metadata.
- [ ] Use one shared tab collection; split view displays two tabs from it and preserves each tab's profile identity.
- [ ] Preserve existing normal/private tab behavior only after source and lifecycle audit.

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
**Status: Planned**

- [ ] Define the Rust-owned network/transfer API and strict profile-bound request context.
- [ ] Implement bounded HTTP/HTTPS request execution for Arcane-owned transfers.
- [ ] Define TLS, redirect, cookie/header, proxy-policy, timeout, and certificate-error behavior without bypassing browser-engine security.
- [ ] Prevent cross-profile cookie, credential, cache, and temporary-file access.
- [ ] Provide structured progress events with throttling/coalescing; no per-chunk UI updates.
- [ ] Implement cancellation, pause/resume boundaries, retry policy, and deterministic cleanup.
- [ ] Keep browser page networking inside Chromium unless a specific engine interception feature explicitly routes it through the approved network policy.

## Stage 6 — Downloads and shared acceleration
**Status: Existing Kotlin/Cefrium download source and torrent source are candidates for audit; Rust transfer engine not implemented**

- [ ] Move regular HTTP/HTTPS transfer processing into Rust behind the Kotlin contract.
- [ ] Preserve default Downloads/Arcane Browser publishing and per-download SAF destination selection in Kotlin.
- [ ] Implement single-stream HTTP transfer as the safe baseline.
- [ ] Add optional segmented HTTP Range downloading with bounded parallel requests, validator/length checks, safe segment assembly, and automatic single-stream fallback.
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
- [ ] Preserve seeding disabled by default; if enabled, stop at the first enabled ratio/time limit (defaults ratio 1.0 and 60 minutes; at least one limit enabled).
- [ ] Keep Android background execution bounded and compliant; do not promise indefinite transfer execution.

## Stage 8 — Privacy, permissions, and content control
**Status: Existing source candidate; revised profile-bound audit pending**

- [ ] Audit per-profile website permissions and Android runtime prerequisites.
- [ ] Audit EasyList/EasyPrivacy loading and profile-specific protection exceptions.
- [ ] Preserve private-session-only permission and protection decisions.
- [ ] Preserve normal-profile site-data inventory and cookie metadata-only inspection; never expose cookie values.
- [ ] Keep private site data out of persistent inventory and provide whole-session clearing only.
- [ ] Review all network paths, DNS, redirects, downloads, media processing, and background jobs for profile isolation and privacy leakage.
- [ ] Tor remains deferred; do not add Arti, Orbot, a bundled daemon, Tor settings, or Tor-specific code in this reset.

## Stage 9 — Advanced browsing and customization
**Status: Existing source candidate; revised integration pending**

- [ ] Audit and retain split view using the shared tab collection.
- [ ] Preserve per-tab profile identity and independent navigation in both panes.
- [ ] Audit tab reordering, close-other-tabs, and split pair persistence.
- [ ] Preserve per-profile appearance and toolbar customization.
- [ ] Complete premium motion polish without transforming Chromium surfaces or adding continuous effects.

## Stage 10 — Consolidated verification and release
**Status: Not started; intentionally blocked until all implementation stages are complete**

- [ ] Build verification for Android and Rust toolchains/ABIs.
- [ ] Browser-engine integration, process lifecycle, Activity recreation, and renderer recovery.
- [ ] Profile isolation tests across cookies, storage, history, permissions, Rust networking, downloads, temporary files, and deletion.
- [ ] Regular download tests: single stream, segmented range, unsupported range, invalid/missing validators, changed content, cancellation, pause/resume, disk-full, and publication failure.
- [ ] Torrent tests: magnet/file ingestion, peer concurrency, acceleration on/off, fast-resume, seeding limits, publication, and Android background restrictions.
- [ ] Media-session and playlist/stream processing verification.
- [ ] Split-window navigation, lifecycle, renderer failure, and memory verification.
- [ ] Security/privacy review, network leak review, dependency/license review, and supported-device compatibility.
- [ ] CPU, RAM, startup, transfer throughput, thermal, and battery profiling.
- [ ] Update all completion statuses based on observed results, not source presence alone.

## Working rules

- Inspect exact source before every implementation change.
- Prefer one consolidated, carefully scoped implementation pass over many small patches.
- Preserve established behavior unless the revised architecture requires a change; explain the reason.
- Do not silently select a major boundary, library, or behavior where the decision is still open.
- Keep source, ADRs, architecture, roadmap, and changelog synchronized.
- Do not run builds or tests until Stage 10.
- Do not mark a feature complete based only on source implementation.
