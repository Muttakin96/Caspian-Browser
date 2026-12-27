# Changelog

Notable project changes are recorded here. Entries describe repository changes, not unverified feature completion.

## Unreleased

- Advanced the bounded Stage 8 merged-manifest/first-launch probe: API 37.2 SDK/image setup, Rust installation, debug APK compilation, manifest inspection and native-object inspection pass. Emulator startup exposed the API 37+ enforced 6 GiB userdata minimum (with a 1.2x host-space safety factor); a 2 GiB AVD override cannot reduce it. The workflow now configures the actual 6 GiB minimum, removes build-only Rust/NDK/Gradle/platform outputs after APK inspection, and requires at least 8 GiB free before boot. First-launch runtime/network evidence remains pending; see `docs/reports/mlkit-runtime-applicability.md` and the Stage 8 workflow.

- Replaced the initial blocking HTTP response reader with asynchronous chunk streaming and cancellation-aware waits. Added response-header and body-inactivity deadlines. Runtime ownership and JNI/download integration remain pending.

- Added the initial `arcane-net` Rust HTTP transport crate with profile/operation-correlated GET/HEAD requests, bounded redirects/headers, a connect timeout, default TLS verification, and cancellation checks between blocking body reads. Interruptible reads remain a prerequisite for transfer integration. It is not yet connected to JNI or Cefrium downloads; authentication and Android trust/proxy integration remain pending.

- Standardized the Kotlin–Rust bridge decision on direct JNI across StreamPortal and Arcane Browser; Arcane's JNI bootstrap and Android native build integration are implemented in source, with build/runtime verification deferred.

- Added the initial Android application scaffold using Kotlin, native Views, and XML.
- Pinned the initial Android/Gradle/Cefrium toolchain baseline and documented the lack of build verification.
- Added Cefrium SDK and documented AndroidX runtime dependencies.
- Added generated Arcane portal artwork in adaptive Android launcher resource format.
- Added the application-owned browser engine/session contract without Cefrium types.
- Added the first Arcane-identity premium-minimal browser shell in native XML, with a restrained violet palette and custom vector assets.
- Recorded the approved visual direction and presentation-only interaction boundary in ADR 0006.
- Defined app-owned tab/profile/session ownership, a two-live-session starting budget, LRU eviction, Activity reattachment, and process-death restoration behavior in ADR 0007.
- Added an Application-retained tab workspace, normal-tab metadata persistence, and process-memory-only private tabs.
- Added the engine-neutral session attach/detach lifecycle seam and a two-session access-ordered LRU manager.
- Added ADR 0009 documenting session cache ownership, eviction, host lifecycle, and adapter dependencies.
- Added a two-column tab overview with selection, close, and normal/private tab creation controls.
- Documented tab workspace persistence and current engine-integration limits in ADR 0008.
- Added the initial Cefrium 0.23.0 surface adapter, including profile selection, navigation/loading/title callbacks, lifecycle forwarding, and Activity surface transfer.
- Reviewed the adapter's used Cefrium 0.23.0 public API names and signatures against the official API reference; binary compilation and runtime behavior remain unverified.
- Added ADR 0010 documenting the Cefrium adapter boundary, API evidence, and verification limits.
- Implemented the private-context keeper in the engine-neutral session manager: the detached keeper reserves one of two browser slots, preserves the shared incognito context across page-session eviction, participates in lifecycle/live-session accounting, and rebinds across Activity recreation. Cefrium runtime behavior remains unverified.
- Updated architecture and roadmap documentation; adapter source has not been build-verified.
