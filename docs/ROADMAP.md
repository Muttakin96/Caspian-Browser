

### Stage 8 ML Kit applicability and authorized verification — updated 2026-12-30

- [x] Inspect Caspian's source manifest, application startup and selected dependency composition for direct ML Kit initialization/API use.
- [x] Verify Cefrium's documented full-GMS startup-provider behavior and disabled GenAI Prompt API against its current component inventory.
- [x] Build the optimized release AAB with R8/resource shrinking and inspect the merged manifest/native objects in Stage 8 run [#64](https://github.com/Muttakin96/Caspian-Browser/actions/runs/52606615230). The Gradle build and Rust native compilation completed successfully.
- [x] Create a clean Android API 35 Google APIs 16 KB x86_64 emulator and generate the device-specific release APK set from the optimized AAB.
- [x] Transfer all device-specific APK splits with SHA-256 verification and commit the PackageInstaller session successfully in run [#64](https://github.com/Muttakin96/Caspian-Browser/actions/runs/52606615230).
- [x] Install Caspian, launch `MainActivity`, observe the clean first launch, and confirm Cefrium logged `browser ready`. The filtered runtime log showed no app fatal exception.
- [x] Capture the four Cefrium R8 identifier-name warning targets against the generated release mapping. None of the four target implementation classes appears as an R8 program class in that mapping; this alone does not prove that optional dynamic-module lookup is safe.
- [ ] Exercise actual browser navigation to `https://example.com` and verify the HTTPS CONNECT destination. Run [#67](https://github.com/Muttakin96/Caspian-Browser/actions/runs/52621957982) adds this missing test; its result is pending.
- [ ] Review the four Cefrium R8 identifier-name warnings against the SDK's dynamic-module behavior and runtime evidence. Do not add speculative keep rules or suppress warnings.
- [ ] Complete broader Stage 8 checks: feature/regression tests, profile/privacy isolation, downloads, security, compatibility, performance, and physical-device verification.

**Evidence boundary:** Run #64 proved optimized AAB build, x86_64 API 35 16 KB emulator installation, app startup, and Cefrium initialization. It did not navigate to a webpage; its empty HTTPS capture is not evidence that networking is broken. Do not change `compileSdk`, remove dependencies, or disable providers based only on static warnings. See `docs/reports/mlkit-runtime-applicability.md` and `docs/reports/stage8-runtime-probe-summary.md`.

# Caspian Browser implementation roadmap

This is the consolidated roadmap. It preserves the original nine-stage product plan and its feature requirements while integrating the revised Kotlin + Rust + direct JNI architecture. The original stage numbering and scope remain intact; Rust work is placed in the stages where it belongs rather than replacing the product roadmap.

**Status policy:** A checked item means its source implementation was present in the pre-reset project or has since been added. It does not mean that implementation has passed the revised architecture audit or final verification. Items marked for audit must be checked against current source before reuse or modification. A stage is complete only when its implementation, documentation, and exit criteria are verified.

**Verification policy:** Do not run builds or tests during implementation. Consolidated build, runtime, compatibility, security, and performance verification is Stage 8, after all implementation stages are complete. Source-level checkmarks are not build/runtime verification.

## Distribution intent (2026-12-27)

Caspian Browser is currently intended for the user's personal use, not public or commercial distribution. Do not treat public-distribution codec patent clearance as a blocker for ongoing personal-use engineering. Before any decision to publish or distribute Caspian publicly, reassess H.264/AAC patent licensing for the actual territories, distribution model and selected Cefrium SDK, along with recipient-facing source delivery and other release obligations. This deferral does not waive or remove applicable open-source license, attribution or notice obligations during development and use.

## Stage 0 — Foundation and architecture

**Status: Stages 1–7 bounded source audits and implementation are complete at source level; the Gradle 9.7.1 wrapper and Cargo.lock are committed; Cefrium release assets/signature/AAR checksum, libtorrent4j ABI binaries, and Cargo license archive integrity are verified. The bounded Cargo uncommon-family and package-specific notice review is complete. Remaining engineering work is final linked-component/license-election reconciliation, manual review of extracted notices and runtime terms applicability, reproducible build/CI closure, and consolidated build/runtime/security/performance verification. Caspian's provisional SPDX 2.3 dependency-inventory SBOM has been generated and externally validated. It includes the Chromium engine root and resolved Gradle/Cargo metadata, but not Cefrium's 310 omitted internal component records or unverified native object-level candidates. The pinned Cefrium 0.24.0 SPDX SBOM is defective and remains a supply-chain evidence gap for the current build. Upstream Cefrium 0.24.1 (2026-12-28) now publishes a corrected SPDX 2.3 SBOM for the same Chromium 158.0.8127.108 engine; the project remains pinned to 0.24.0 pending an explicit dependency-update review. A vendor clarification/correction request was sent on 2026-12-27. Recipient-facing MPL source publication and codec patent clearance are conditional release tasks if public distribution is considered; Caspian is currently personal-use only.**

### Original project foundation
- [x] Establish project identity, private repository, and documentation baseline.
- [x] Record Cefrium as the initial browser engine and preserve an engine-agnostic boundary.
- [x] Select Kotlin with native Android Views and XML; exclude Jetpack Compose.
- [x] Establish the single `:app` module.
- [x] Pin application ID `com.revivelabs.caspianbrowser` and initial version `0.1.0`.
- [x] Add Gradle settings, version catalog, app configuration, manifest, Activity, and layout.
- [x] Add Cefrium 0.24.0 and documented AndroidX runtime dependencies.
- [x] Generate adaptive launcher resources from project artwork.
- [x] Add the official Gradle 9.7.1 wrapper scripts/JAR and pin the distribution URL with its published SHA-256 checksum; execution/build verification remains Stage 8.
- [x] Review Cefrium 0.23.0 public API signatures used by the adapter against official API documentation.
- [ ] Verify Cefrium artifact resolution and adapter compilation during Stage 8.
- [x] Generate and commit the root Cargo.lock with the pinned Rust 1.85.1 GitHub Actions workflow; declare it as an input to the Gradle native build task.
- [ ] Establish and verify reproducible build/CI execution during Stage 8.
- [x] Resolve the Gradle runtime dependency graph, complete dependency locking and SHA-256 verification metadata during Stage 8 (145 selected runtime coordinates after the approved GMS exclusions; see `docs/reports/gradle-dependency-inventory.md`).
- [x] Complete bounded Cargo license-family triage for Unicode-3.0, ISC, Zlib, BSL-1.0, Unlicense, CDLA-Permissive-2.0, BSD-3-Clause and embedded notices (see `docs/reports/cargo-license-uncommon-family-triage.md`).
- [x] Review canonical texts for the uncommon license families and public exact-version/source mirrors for selected package notices; record the precise evidence boundary in `docs/reports/cargo-license-text-review.md`.
- [x] Extract the retained Cargo archive and verify all 210 manifest entries against SHA-256 values; complete the bounded manifest-driven review of package-specific notices, including retained COPYRIGHT, NOTICES.md, LICENSE-THIRD-PARTY and nested notice files (see docs/reports/cargo-license-archive-verification.md and docs/reports/cargo-license-text-review.md).
- [x] Complete the bounded source-based review of retained native/Cargo license and notice texts, including the targeted package-specific and uncommon-family follow-ups. This is not a line-by-line legal opinion; final license elections and exact Android linked-component reconciliation remain Stage 8 work.
- [ ] Complete license election and final linked-component reconciliation during Stage 8; prepare recipient-facing attribution, corresponding-source links and consolidated notices if/when distribution is planned. Recipient-facing delivery is deferred while Caspian remains personal-use only.

### Revised architecture and Rust foundation
- [x] Establish Kotlin/native Views/XML + Rust core + Cefrium adapter technology split.
- [x] Keep Kotlin responsible for Android UI, platform APIs/lifecycle, tabs, profile registry, and browser-engine adapter.
- [x] Assign performance-sensitive networking, regular HTTP transfer processing, reusable network utilities, and selected media/playlist processing to Rust where appropriate. Rust is the chosen native-core language for its memory-safety advantages and reduced exposure to common memory-corruption vulnerabilities; unsafe code, dependencies, logic and JNI boundaries still require security review.
- [x] Keep Cefrium 0.24.0 behind an engine-neutral adapter; keep browser page networking and playback inside Chromium unless a separately approved integration changes that boundary.
- [x] Record strict profile isolation across Kotlin and Rust; Rust must never rely on a mutable global active-profile value.
- [x] Record one shared tab collection for normal and split-window browsing.
- [x] Record one shared Download Acceleration setting with separate HTTP and torrent concurrency behavior.
- [x] Defer Tor completely for this implementation pass; do not add Arti, Orbot, a bundled daemon, or Tor-specific settings/code.
- [x] Add root Cargo workspace and platform-independent `rust/caspian-core` crate.
- [x] Add `rust/caspian-net` and `rust/caspian-jni` crate boundaries.
- [x] Define validated profile/operation identities, typed core errors, and cooperative cancellation.
- [x] Select direct JNI as the Kotlin–Rust bridge standard, matching StreamPortal; do not introduce UniFFI unless explicitly approved.
- [x] Define supported Android ABIs, pinned Rust toolchain, cargo-ndk integration, and generated native-library packaging.
- [x] Enforce cargo-ndk 3.5.4 at the Gradle native-build boundary before invoking the Android Rust build.
- [x] Cross-check the selected JDK 25 / Gradle 9.7.1 / AGP 9.4.0 combination against official Gradle, Android Gradle Plugin, and Cefrium compatibility requirements; build verification remains Stage 8.
- [x] Complete bounded source ownership audits for Stages 1–7 and record retain/adapt decisions for the components reviewed; an exhaustive repository-wide file-by-file classification is not claimed.
- [x] Map the audited feature behavior, persistence, dependencies, and lifecycle ownership in `docs/RESET_AUDIT.md` and the stage checkpoints.
- [x] Commit Cargo.lock and wire it into Gradle native-task input tracking; the workflow performs dependency resolution only and is not a build/test.
- [x] Complete Gradle runtime dependency resolution and locking for the selected 145-coordinate graph; pruned checksum metadata was re-resolved successfully.
- [ ] Complete reproducible build/CI verification during Stage 8.
- [x] Retrieve and verify Cefrium 0.24.0 NOTICE, SPDX SBOM, signed checksum manifest and detached signature; retain the signed upstream files unchanged. The SBOM is structurally defective and incomplete. A vendor clarification/correction request was sent on 2026-12-27; this is a tracked, non-blocking upstream risk, not a development gate. Cefrium's 310-component inventory is supplementary evidence, not a corrected signed SBOM. Caspian's provisional SPDX inventory is generated and validated; final component reconciliation remains open.
- [x] Inspect published libtorrent4j 2.1.0-39 ABI binaries for all supported Android ABIs and retain hashes, build IDs and symbol/source evidence.
- [x] Collect and retain exact license/notice files for all 119 Android-target Cargo registry packages (210 files, zero missing); complete manual legal review separately.
- [ ] Before public distribution, obtain written H.264/AAC patent-rights confirmation for the selected Cefrium SDK and the actual intended distribution territories/model. Deferred while Caspian remains personal-use only.
- [x] Publish and independently verify the expanded MPL source candidate, including the exact pinned libtorrent4j build repository, Android scripts/configuration and recursive source submodules (run [52003501708](https://github.com/Muttakin96/Caspian-Browser/actions/runs/52003501708); [expanded candidate](https://github.com/Muttakin96/Caspian-Browser/releases/tag/mpl-source-candidate-34a7f1d297e7); independent verification [52004731847](https://github.com/Muttakin96/Caspian-Browser/actions/runs/52004731847)). The private candidate is not recipient-accessible. Exact shipped-binary reconciliation and recipient-facing publication are conditional release tasks if an APK is distributed; Caspian is currently personal-use only.

**Exit criteria:** The original Android project baseline and product requirements remain documented; Kotlin/Rust/engine boundaries and bounded Stages 1–7 source audits are explicit. The wrapper and Cargo lockfile inputs are committed, and Gradle rejects an unpinned cargo-ndk version before native compilation. Cefrium's signed release files, the published libtorrent4j ABI inspection and the exact Cargo license-file archive are retained. Stage 8 must resolve the Gradle runtime graph/locking, finalize linked-component/license elections, establish reproducible CI, and perform consolidated build/runtime/security/performance verification. The upstream Cefrium SBOM defect is tracked but non-blocking; Caspian's own SBOM is generated and validated during Stage 8. Exact MPL binary/source reconciliation, recipient-accessible source publication, and codec patent clearance are conditional release tasks if public distribution is considered; Caspian is currently personal-use only.

## Stage 1 — Browser architecture and application shell

**Status: Shell/session source audit complete; source-level lifecycle/resource ownership decisions are documented; runtime verification remains pending for Stage 8**

- [x] Define application-owned browser engine/session contract.
- [x] Define tab, profile, and live-session ownership/lifecycle policy, including private-context continuity.
- [x] Implement process-retained workspace and normal-tab metadata persistence; keep private metadata memory-only.
- [x] Implement two-instance manager policy with private-context keeper and normal-tab LRU behavior.
- [x] Implement initial Cefrium adapter behind the engine-neutral contract.
- [x] Own the tab workspace and session manager from CaspianApplication.
- [x] Connect tab selection/closure/creation to session activation and keeper synchronization.
- [x] Attach active browser surfaces to the browser content host and restore saved URLs after session eviction.
- [x] Connect initial back, forward, home, and address submission controls.
- [x] Implement Caspian identity with premium-minimal visual direction and two-column tab overview.
- [x] Audit and retain/adapt the Kotlin native Views/XML shell; keep Compose excluded (bounded source audit complete; runtime verification remains Stage 8).
- [x] Re-establish Activity/process lifecycle, renderer recovery, permissions, and surface attachment without stale Activity references at source level; verify runtime behavior in Stage 8.
- [x] Re-verify the two-live-browser resource budget and private-context keeper ownership at source level; verify actual memory/lifecycle behavior in Stage 8.
- [x] Define native resource lifetime, callback/error ownership, and teardown: Tokio runtime/HTTP transport are process-lifetime; the process-owned download manager uses bounded executors; JNI response handles close explicitly; profile/private teardown drains operations before clearing state. Do not add an artificial Activity/global shutdown API.
- [ ] Final shell/session lifecycle verification in Stage 8.

**Exit criteria:** The application shell owns browser state cleanly, engine-specific types do not leak beyond the adapter, and Activity/process/session lifecycle behavior is verified.

## Stage 2 — Cefrium integration

**Status: Cefrium 0.24.0 paired SDK/plugin update and adapter/permission/download source audits complete; artifact resolution, compilation and runtime verification remain pending for Stage 8**### Engine and navigation integration
- [x] Create surface-mode browsers for normal and private tabs.
- [x] Map URL, title, loading, progress, and main-frame load errors to app-owned callbacks.
- [x] Map browser navigation and host lifecycle methods.
- [x] Keep Cefrium SDK types isolated in the adapter package.
- [x] Connect adapter sessions to Activity content and lifecycle.
- [x] Reconcile the existing adapter audit with Cefrium 0.24.0 public API changes and keep experimental APIs isolated; source review complete, compilation remains Stage 8.
- [ ] Verify adapter compilation against the resolved Cefrium 0.24.0 SDK/plugin pair during Stage 8.
- [ ] Verify private keeper behavior and Activity recreation during Stage 8.
- [x] Enable Cefrium native Android media-session integration for browser audio/video playback and system media controls; media playback remains inside Chromium.

### Permissions and renderer recovery
- [x] Add engine-neutral website permission request and cancellation events.
- [x] Implement Allow this time, Always allow, and Block prompts with profile-scoped normal decisions and temporary private decisions.
- [x] Add Site permissions management for saved allow/block decisions.
- [x] Gate grants on Android runtime permissions where the platform delivers the website request.
- [x] Add user-initiated app-level Location access preauthorization; websites still require a separate per-origin decision.
- [x] Forward renderer termination through the engine-neutral session listener.
- [x] Add per-tab manual recovery state; do not auto-reload after a renderer crash or LRU session recreation.
- [x] Add explicit Reload page action that replaces the dead session and restores the last URL.
- [x] Re-audit permission cancellation, Android permission prerequisites, renderer termination, manual recovery, and Activity recreation against the current adapter; source audit and targeted cancellation correction complete, runtime verification remains Stage 8.
- [ ] Verify engine lifecycle and renderer recovery in Stage 8.

### Download and browser-engine contracts
- [x] Add engine-neutral download request, progress, and profile-record contracts.
- [x] Connect Cefrium per-browser download decisions and profile-level observation.
- [x] Add default public Downloads publishing and per-download Android document-picker destination through app-specific staging.
- [x] Add process-owned download coordination and persistent-profile restore after process restart.
- [x] Add download list with pause, resume, cancel, and remove-from-list actions.
- [x] Preserve Cefrium as the source of browser download requests while routing eligible regular GET transfers through the approved Kotlin/Rust download contract; retain Cefrium fallback for unsupported/non-GET cases.
- [ ] Verify downloads, SAF providers, process restart, and private-context lifecycle during Stage 8.

**Exit criteria:** Cefrium remains isolated behind the engine-neutral contract; browsing, permissions, renderer recovery, media-session behavior, and download request handoff are verified.

## Stage 3 — Core browsing

**Status: Core browsing and Google-default search-provider source audit complete; runtime verification remains pending for Stage 8**

- [x] Resolve web addresses separately from plain-text search queries.
- [x] Default to Google and let users select Google, Bing, DuckDuckGo, or Brave Search in Settings; persist the preference per profile.
- [x] Back, forward, reload, and stop controls with navigation-state enablement.
- [x] Address focus selection and page-loading progress feedback.
- [x] URL/search resolution and configurable search-engine preference.
- [x] Local profile-scoped bookmarks and history; private browsing excluded; history can be cleared per profile.
- [x] Website permission prompt and saved-decision management.
- [x] Add dedicated Settings screen and route it from More; place search engine and saved site-permission management there while retaining immediate actions in More.
- [x] Manual renderer-crash recovery with per-tab state and explicit user reload.
- [x] Preserve the last selected normal tab while private browsing; restore it when the final private tab closes, the task finishes, or the process is restored.
- [x] Ignore malformed or duplicate saved tab entries without discarding other valid normal tabs.
- [x] Restore normal tab metadata, selected tab, last known URL/title, and manual renderer-recovery marker after process death; recreate the page from its last URL after session eviction.
- [x] Define the recovery boundary: renderer history stack, JavaScript heap, form input, media playback, and in-page scroll position are not promised across eviction/process death (ADR 0007).
- [x] Re-audit address/search resolution, navigation state, tab restoration, bookmarks, history, and recovery behavior against the current source; record remaining accessibility hit-area refinement in docs/RESET_AUDIT.md.
- [x] Keep page requests, cookies, browser cache, and page networking within Chromium/Cefrium; Rust is used only for the approved Caspian-owned download transport.
- [x] Preserve compact familiar browser controls, keyboard/focus behavior, and accessible 48dp hit areas for profile and address-bar trailing controls; source-level correction recorded in docs/RESET_AUDIT.md.
- [ ] Final browsing and persistence verification in Stage 8.

**Exit criteria:** Ordinary daily browsing works with predictable navigation and persistence, and browser page networking remains within the approved engine boundary.

## Stage 4 — Profiles and customization

**Status: Kotlin/Rust profile identity, isolation boundaries, download-snapshot readiness, and native-operation deletion coordination audited and implemented in source; runtime verification remains pending for Stage 8**

### Profiles and data isolation
- [x] Persistent profile registry with stable engine IDs and editable display names.
- [x] Create, rename, select, and delete profiles from the dedicated Settings screen.
- [x] New normal tabs inherit the selected profile; existing tabs retain their assigned profile.
- [x] Keep the built-in Default profile protected from deletion and renaming.
- [x] Block deletion while tabs or active downloads use the profile.
- [x] Delete Cefrium-owned profile data through its public API; honor deferred deletion when the engine has already opened the profile during this process.
- [x] Remove Caspian bookmarks, history, search preferences, and saved website permissions when deleting a profile.
- [x] Scope search provider preference and download observation/history by profile.
- [x] Enforce explicit profile ownership on browser sessions, Rust requests, native transfers, checkpoints, and temporary files; no mutable global active-profile state.
- [x] Keep Rust operations bound to explicit validated profile IDs; never use a mutable global active-profile value.
- [x] Isolate browser storage, cookies, cache, service workers, permissions, history, bookmarks, and preferences per normal profile; private state remains ephemeral.
- [x] Implement safe profile deletion across native work: block new work, cancel/drain profile operations, clear native checkpoints and profile-owned state, then remove browser/app data.
- [x] Keep private browsing ephemeral and out of persistent profile/Rust metadata.
- [x] Re-audit stable profile ID format and Kotlin/Rust validation compatibility.

**Stage 4 source-audit note (2026-12-25):** Kotlin and Rust profile ID validation are compatible; Rust requests carry explicit profile and operation identity, and no global active-profile state exists. Private tabs are memory-only and use Cefrium incognito context. The Rust HTTP bridge has no current Kotlin product-flow caller, so it owns no active profile-scoped transfer/cache state today. When Stage 6 connects Rust transfers, profile deletion must gain profile-scoped stop/reject-new-work and operation-drain handling before Rust-owned resources are introduced. Download snapshot readiness is now fail-closed in the coordinator. Runtime isolation and UI behavior remain Stage 8 verification.

### Appearance and toolbar
- [x] Add an independent Customize profile selector that does not change the profile inherited by new tabs.
- [x] Add per-profile Caspian Violet, Midnight Blue, and Obsidian palettes plus optional custom accent color.
- [x] Add per-profile Home shortcut visibility and compact toolbar spacing while retaining back/forward, tabs, and More.
- [x] Record per-profile appearance and toolbar behavior in ADR 0018.
- [x] Apply the active profile palette to the browser shell, address field, navigation accents, tab-overview surface/actions, and individual tab cards.
- [ ] Complete remaining visual polish and final verification.
- [x] Establish shared restrained motion primitives for screen transitions and screen entrance.
- [x] Apply the shared entrance treatment to AlertDialogs and the selected tab card; respect the system animator setting.
- [ ] Add restrained control feedback motion where it improves clarity; complete motion polish and reduced-motion/accessibility verification.
- [ ] Final profile isolation, deletion, persistence, and customization verification in Stage 8.

**Exit criteria:** Profiles remain isolated across browser and native operations, deletion is safe, private state is ephemeral, and customization does not introduce avoidable performance overhead.

## Stage 5 — Privacy and content control

**Status: Privacy and content-control source audit complete; strict private-origin torrent restriction implemented; runtime/security verification pending for Stage 8**

- [x] Load EasyList and EasyPrivacy through Cefrium's daily-cached filter-list loader.
- [x] Enable request blocking by default for each normal profile, with a per-profile off switch.- [x] Persist per-profile site exceptions and provide a current-site toggle in More.
- [x] Manage and remove site exceptions from Settings.
- [x] Record the default-on, profile-scoped filtering policy in ADR 0019.
- [x] Add EasyList/EasyPrivacy attribution and dual-license notice in Settings and `docs/THIRD_PARTY_NOTICES.md`.
- [x] Keep private browsing protected by default without persisting private site exceptions.
- [x] Add private-session-only site exceptions; clear them when the final private tab closes, the task finishes, or the process dies.
- [x] Add a confirmed Clear private session action in More; close every private page session before the incognito keeper and clear temporary private permissions, content-protection exceptions, pending download consent, and unfinished private staging data.
- [x] Keep private cookies and site data inaccessible to the persistent Settings manager; use whole-session clearing rather than selective private-data controls (ADR 0021).
- [x] Add profile-scoped site-data inventory and per-site clear actions using Cefrium's profile API.
- [x] Add per-site cookie inspection/deletion through Cefrium's experimental profile cookie manager; display metadata only, never cookie values.
- [x] Keep website permission decisions profile-scoped; private decisions are ephemeral.
- [x] Audit per-profile website permissions and Android runtime prerequisites.
- [x] Audit EasyList/EasyPrivacy loading and profile-specific protection exceptions.
- [x] Preserve private-session-only permission and protection decisions during any session-manager or profile changes.
- [x] Preserve normal-profile site-data inventory and cookie metadata-only inspection; never expose cookie values.
- [x] Keep private site data out of persistent inventory and provide whole-session clearing only.
- [x] Reject private-tab magnet and .torrent entry points before they can create app-wide persistent torrent records; existing normal-tab transfers remain unchanged.
- [ ] Final privacy, filtering, and isolation verification in Stage 8.

**Exit criteria:** Privacy controls work as documented without unnecessarily breaking ordinary sites, leaking profile data, or persisting private-session state.

## Stage 6 — Media and downloads

**Status: Native HTTP GET transfer path connected to the existing coordinator and download actions at source level; lifecycle and verification work remains open**

**Source checkpoint (2026-12-26):** Native Rust HTTP now executes eligible GET browser downloads; Cefrium remains the fallback for native failures and non-GET requests. Kotlin retains consent, staging, destination selection, records, publishing and lifecycle. TorrentEngine owns one libtorrent4j session and applies the global 200/300/450 connection limits for Off/Balanced/Fast; torrent records remain app-wide. The engine-neutral request carries originating normal-profile identity and a URL-scoped cookie provider bound to the exact Cefrium profile; private requests use their session's in-memory incognito profile and carry no persistent profile ID. JNI/Rust now accept an optional Cookie value separately from ordinary headers, support validated single Range and optional If-Range parameters, disable automatic redirects, and expose only allowlisted response metadata. A Kotlin worker-thread helper resolves up to ten redirects and fetches fresh cookies for each exact destination URL. The native request executor now consumes this profile-bound cookie provider through the coordinator. A reusable single-stream worker now streams to a temporary file, validates HTTP status/content encoding/declared length, throttles progress callbacks, and promotes only complete files into the staging path. A separate segmented worker probes `bytes=0-0`, requires `206`, `Accept-Ranges: bytes`, known total length and a strong ETag or Last-Modified validator, then verifies every segment's status, final URL, validator, exact Content-Range and byte count before positional assembly. Segment concurrency is bounded to six, batches are bounded, and unsafe Range responses return `null` for single-stream fallback. The bounded manager and acceleration-aware runner are now connected to the existing coordinator and download list/actions. Native GET records share the current record model; normal validator-backed checkpoints are restored after process restart; private transfers remain memory-only. Normal-profile native record history now survives process death; private records remain memory-only. Segmented pause now persists completed batch ranges atomically and resumes only missing segments using the original segment size and validator; incomplete in-flight segments are safely re-requested. Runtime behavior remains unverified. SAF write failures now attempt to truncate the newly created document while retaining the staging source for retry; provider-specific cleanup still requires Stage 8 verification. Strict private-tab torrent rejection is implemented; existing normal-tab transfers remain unchanged.

### Existing browser downloads and file publishing
- [x] Define engine-neutral download request, progress, and profile-record contracts.
- [x] Implement Cefrium download decision handoff and Kotlin process-owned download coordination.
- [x] Support public Downloads default and per-download Android document-picker destination.
- [x] Use app-specific staging and MediaStore/SAF publishing without broad storage permissions.
- [x] Support process-owned profile observation, persistent-profile restore, and independent download lifecycle.
- [x] Add download list and pause/resume/cancel/remove controls.
- [x] Audit current `BrowserDownloadCoordinator`, Cefrium download callback, staging, and `DownloadFileStore` behavior before changing transfer ownership.
- [x] Preserve Kotlin ownership of destination selection, staging paths, MediaStore/SAF publishing, download records, and Android lifecycle coordination.
- [x] Preserve normal/private download rules, profile ownership, interrupted-download recovery, and staging cleanup.
- [ ] Verify normal and private downloads, interrupted/resumed downloads, storage-provider behavior, and process restart in Stage 8.

### Rust regular HTTP/HTTPS transfer engine
- [x] Define the initial Rust HTTP request contract with explicit profile and operation identity.
- [x] Add asynchronous HTTP GET/HEAD transport with URL/header validation; automatic redirects are disabled and resolved through a bounded Kotlin helper.
- [x] Set 15-second connect timeout, 60-second response-header deadline, and 30-second body inactivity timeout.
- [x] Make response streaming cancellable while awaiting network data, using 100-millisecond cancellation polling.
- [x] Keep TLS certificate verification enabled by default; reject URL credentials and ordinary Authorization headers; accept only a separate request-scoped Cookie value, with no cookie jar, credential store, or response cache.
- [x] Add JNI HTTP GET/HEAD entry points with optional Cookie, single Range and If-Range inputs; expose status/final URL and allowlisted response metadata; retain streamed chunk reads, cancellation and explicit close.
- [x] Use one lazily initialized process-level Tokio runtime shared by native HTTP operations, with two async worker threads; do not create a runtime per operation.
- [x] Define and implement the request-scoped, in-memory, profile-bound cookie provider and optional JNI/Rust Cookie argument; never persist or log cookie values.
- [ ] Verify Android trust-store/user-certificate and proxy-policy compatibility.
- [x] Connect the Rust transfer engine and manual redirect helper to the existing Cefrium-to-Kotlin download request flow for GET-only requests; retain Cefrium fallback for native failures and non-GET requests.
- [x] Implement a bounded single-stream HTTP worker with identity encoding, response-length validation, throttled progress callbacks, cancellation checks and atomic staging-file promotion.
- [x] Connect the single-stream worker through the coordinator, expose native records/actions, and route unsupported authentication/response cases back to Cefrium.
- [x] Implement standalone segmented HTTP Range transfer with bounded parallel requests, validator/length checks, safe positional assembly, and a clear unsupported-range result for single-stream fallback.
- [x] Connect segmented/single-stream selection to the coordinator and expose native transfer records/actions.
- [x] Add throttled progress callbacks marshaled to the main thread; keep transfer and segment queues bounded.
- [x] Implement native transfer cancellation, pause/resume boundaries, checkpoint validation, private teardown drain, profile admission gates, and staging cleanup. Retry remains user-triggered; resumed transfers preserve the last verified checkpoint on ordinary failure, while uncheckpointed bytes are retried on the next Resume.
- [x] Keep browser page networking inside Chromium; Rust networking is for explicitly routed native operations such as downloads.

### Shared download acceleration
- [x] Add one shared **Download Acceleration** setting in Settings → Downloads (Balanced default).
- [x] Implement Off, Balanced (default), and Fast with independent bounded HTTP segment and torrent session connection policies; performance tuning remains Stage 8.
- [x] Off uses single-stream regular downloads and preserves libtorrent's default connection behavior.
- [x] Balanced and Fast use bounded, independently selected HTTP segment and libtorrent session-connection limits.
- [x] Use safe single-stream fallback when HTTP Range requests, known length, validators, authentication context, or response consistency do not support safe segmented assembly.
- [x] Obtain approval and define the request-scoped, in-memory, profile-bound cookie bridge. Use Cefrium's per-profile `CefriumCookieManager.getCookie(url, callback)` for the exact request URL; do not enumerate or persist the cookie jar.
- [x] Add originating profile identity and a transient URL-scoped cookie-provider capability to the engine-neutral download request; bind it to the exact normal or incognito Cefrium profile.
- [x] Add an optional request-scoped Cookie argument to direct JNI/Rust; redact it from request debug output, disable automatic redirects, and expose only allowlisted response metadata.
- [x] Add validated single-byte-range and optional If-Range request parameters through Kotlin/JNI/Rust; reject malformed or multi-range input.
- [x] Add bounded worker-thread redirect resolution: close each redirect response, validate credential-free HTTP(S) targets, and request a fresh cookie header for every destination URL.
- [x] Integrate redirect resolution with the coordinator; cancel cookie lookup promptly and suppress late cookie callbacks after cancellation. Cookie values remain request-scoped and are not persisted.
- [x] Do not duplicate torrent piece scheduling with the HTTP segment downloader.

### Torrent engine and Android background execution
- [x] Select libtorrent4j as the isolated native torrent engine; support magnet links and .torrent files across configured Android ABIs.
- [x] Define seeding policy: disabled by default; when enabled, stop at the first enabled limit (default ratio 1.0 or 60 minutes). Both limits are independently configurable; at least one must remain enabled (ADR 0022).
- [x] Add folder-preserving torrent destination publishing to MediaStore Downloads or a user-selected SAF folder; automatically publish completed payloads while retaining staging for seeding.
- [x] Add magnet-link entry from the address field and Android VIEW intents; add `.torrent` file selection and Android share/open intents.
- [x] Add torrent records to the Downloads list with progress, pause/resume, remove, and per-torrent destination-folder selection.
- [x] Block torrent creation from private tabs while preserving app-wide transfers started from normal tabs.
- [x] Add durable app-private torrent records, imported `.torrent` metadata copies, per-torrent staging directories, and destination-tree persistence.
- [x] Implement app-owned libtorrent session ownership, asynchronous magnet and `.torrent` addition, alert-driven status snapshots, and pause/resume/remove engine controls.
- [x] Persist libtorrent fast-resume bytes and magnet metadata; request saves when paused or the app backgrounds, and restore active transfers on browser startup.
- [x] Enforce seeding disabled-by-default and configured ratio/time limits in the torrent engine; normal peer uploads during download remain unaffected.
- [x] Add Android 14+ user-initiated data-transfer jobs with required network and job notification; schedule only from visible user actions and fall back to a data-sync foreground service if scheduling fails.
- [x] Add Android 10–13 data-sync foreground-service fallback; pause transfers and request resume data when the system stops execution.
- [x] Handle Android 15+ data-sync foreground-service timeout by pausing transfers and stopping the service promptly.
- [x] Audit and retain/adapt libtorrent4j integration, native ABI packaging, torrent store, fast-resume, and background scheduling.
- [x] Keep torrent engine state and native handles behind the torrent contract.
- [x] Preserve magnet and .torrent ingestion, folder-preserving publishing, and pause/resume/remove behavior.
- [x] Preserve seeding disabled by default and configured ratio/time limits.
- [x] Keep Android background execution bounded and compliant; do not promise indefinite background execution.
- [ ] Verify torrent ingestion, folder publishing, native session lifecycle, fast-resume, seeding enforcement, and process-death recovery in Stage 8.
- [ ] Verify JobScheduler/foreground-service execution, notification behavior, system stops, and process recovery on API 29–35+ in Stage 8.

### Media and playlist processing
- [x] Keep browser audio/video playback and Android media-session integration inside Chromium/Cefrium.
- [x] Keep current HTML5 media playback and media-session integration inside Chromium/Cefrium. No custom playlist/manifest parser is currently required; add Rust processing only when a separate approved Caspian feature needs it.
- [x] Preserve existing browser playback behavior and enable Cefrium media-session integration; runtime/system-control verification remains Stage 8.
- [ ] Verify media-session and any approved playlist/manifest processing in Stage 8.
**Exit criteria:** Regular downloads, torrent transfers, media integration, destination publishing, acceleration behavior, and Android background execution are implemented behind clear ownership boundaries and ready for consolidated verification.

### Stage 6 — Approved native HTTP pause/resume policy (2026-12-26)

- [x] Approve validator-safe resume rules: retain partial bytes only with byte-range support and a strong ETag or Last-Modified validator; resume with Range/If-Range and verify status, exact range, total length, final URL, encoding and validator.
- [x] Require discard-and-restart from zero whenever the server cannot prove the partial data still belongs to the same resource version.
- [x] Separate pause from cancellation; explicit cancel and private-context teardown discard partial data. Normal checkpoints must be atomic/profile-scoped and credential-free; private checkpoints are memory-only and discarded with private context.
- [x] Add the checkpoint metadata/store foundation: AtomicFile persistence for normal profiles, memory-only private checkpoints, profile/operation scoping, exact staging path/length validation, identity encoding, validator and completed-range metadata; no authentication material is stored.
- [x] Implement validator-verified single-stream pause/resume. A checkpoint is retained only with known length, byte-range support, identity encoding and a strong ETag or Last-Modified validator; resume verifies 206, exact Content-Range, total, final URL, encoding and validator.
- [x] Make segmented transfers stop on pause without treating it as user cancellation; atomically checkpoint completed segment batches and resume only missing ranges with the original validator and segment size.
- [x] Preserve the originating HTTP method in the engine-neutral download request; native takeover is GET-only, while POST/form downloads remain on Cefrium.
- [x] Connect the process-owned native HTTP manager to the coordinator with bounded transfer/segment executors, operation-scoped pause/cancel controls, and bounded cancel-and-await draining.
- [x] Persist completed segmented ranges and resume only missing segments; integrate native GET transfer records/actions with BrowserDownloadCoordinator and UI, cancellation/drain and profile deletion.
- [ ] Verify restart, pause/resume, cancellation races and profile deletion during Stage 8.

**Stage 6 history update (2026-12-26):** Normal-profile native download metadata is now persisted in atomic per-record files on record/state transitions and terminal changes, restored into the existing Downloads list, and removed with the record or owning profile. Progress callbacks do not cause disk writes. Private records remain memory-only; cookies and authentication material are excluded. Automatic retry/backoff remains intentionally absent; a user-triggered Resume retries manually. On ordinary failures during a resumed transfer, the last verified single-stream offset or completed segmented batches are now retained, while uncheckpointed bytes are discarded logically and re-requested. Stage 8 verification remains open; SAF truncation is provider-dependent.

## Stage 7 — Advanced capabilities

**Status: Split-window, tab-operation and profile-customization source audit complete; runtime verification remains for Stage 8; Tor deferred**

**Source checkpoint (2026-12-26):** Split view uses the existing `TabWorkspace` collection and persists its two member IDs. Private-tab creation clears split state; split activation rejects private tabs and requires two distinct normal tabs. Each pane is backed by its own tab-keyed Cefrium session and listener, navigation/title/loading callbacks update only that tab, and the selected pane controls the shared address/navigation toolbar. Tab order and pair identity are persisted independently. Closing a split member clears split mode; closing other tabs cancels pending work for removed tabs and retains the requested tab. `BrowserSessionManager` enforces a two-live-session budget; entering split mode evicts cached sessions outside the pair but preserves their tab metadata for later recreation. Appearance, accent and toolbar settings are profile-keyed and applied from each pane's profile. `BrowserMotion` uses short, shared native-View transitions and does not animate Chromium surfaces. The dialog extension now creates the dialog before the shared show helper, avoiding a duplicate `show()` call. Source-level motion helper cleanup is complete; broader visual polish remains deferred to UI review. Orientation, renderer, independent navigation and restoration behavior remain Stage 8 verification.

- [x] Implement split-window browsing using the single shared tab collection and persist the selected pair by stable tab IDs.
- [x] Preserve per-tab profile identity and independent navigation in both panes.
- [x] Audit tab reordering, close-other-tabs, split-pair persistence, and private-tab incompatibility.
- [x] Preserve normal/private tab behavior and the two-live-session budget; split mode uses both slots and closes cached non-pair sessions without deleting their tab metadata.
- [x] Preserve per-profile appearance, accent and toolbar customization across normal and split tabs.
- [x] Defer unapproved advanced controls; no speculative controls or engine-specific coupling added.
- [x] Keep motion centralized in lightweight native-View transitions, honor disabled system animations, avoid Chromium-surface animation, and show each motion dialog once.
- [ ] Review broader premium motion polish during the Stage 8 device/UI pass; implement only concrete, observed usability improvements. Do not add continuous effects or speculative animation.
- [ ] Verify split-window navigation, Activity/process lifecycle, renderer failure, profile isolation, and memory use in Stage 8.
- [ ] Tor routing remains deferred and excluded from this implementation pass; no Tor implementation tasks are authorized by this roadmap.

**Exit criteria:** Advanced tab and split-window features work with shared tab/profile ownership and do not exceed the agreed browser resource budget.

## Stage 8 — Optimization, consolidated verification, and release

**Status: In progress — Stages 1–7 bounded source audits are complete. Stage 8 Gradle dependency resolution, locking, SHA-256 verification metadata, POM license metadata extraction, and embedded JAR/AAR notice extraction are complete. After narrowing Cefrium GMS to the five selected integrations, release and debug runtime graphs each resolve 145 selected external coordinates. The generated artifact-notice report records 134 binary JAR/AAR artifacts inspected and 36 non-empty embedded notice/license files extracted. Reports and the notice archive are committed. Remaining Stage 8 work includes manual review of extracted notice texts, runtime applicability of Google/ML Kit terms, exact linked-component/native reconciliation, final notices, and authorized runtime/build verification. Metadata-only resolution has not compiled the app or Rust code, packaged an APK, or run application tests.**

**Dependency-inventory follow-up (2026-12-27):** Product decision: retain the five Cefrium GMS-backed browser capabilities WebOTP, Cast/Presentation API, Web Push via FCM, Barcode Detection, and fused Geolocation. Do not switch to the no-Google composition. Digital Credentials is not selected. Cefrium documents Play Core app-update/review as unused by its engine and feature-delivery as relevant only to dynamic-feature delivery, which Caspian does not use. The `cefrium-sdk` dependency excludes `com.google.android.play` and `com.google.android.gms:play-services-identity-credentials`. The successful metadata-only Gradle run confirms both release and debug runtime graphs retain all five selected integration dependency paths: `play-services-auth-api-phone`, Cast Framework/Cast, `firebase-messaging`, Play Services Vision, and `play-services-location`; neither Play Core nor Digital Credentials appears in either resolved graph. Both graphs contain 145 selected external coordinates. The lockfile was regenerated. The SHA-256 verification metadata was pruned of exactly five excluded components and the dedicated metadata-only workflow 52032233480 successfully re-resolved release and debug graphs against the pruned file. The explicit app MediaRouter declaration and Cast Framework path remain required for selected Cast support; Gradle selects MediaRouter 1.8.0-beta01 over Cefrium core's 1.7.0 request and the lock pins the beta. POM license metadata is inventoried for all 145 selected coordinates (140 declared; five omissions manually verified). Embedded artifact inspection records 134 JAR/AAR files inspected and 36 non-empty embedded notice/license files extracted. The report/archive are discovery evidence, not proof of notice completeness. Google service/platform terms, native object-level correlation, final linked-component reconciliation, and consolidated recipient notices remain open. No Android/Rust compilation or application tests have been run.
- [ ] Build verification for Android and Rust toolchains/ABIs, including all configured Android ABIs.
- [ ] Verify Gradle/cargo-ndk integration, native library packaging/loading, direct JNI symbol compatibility, and Rust dependency resolution.
- [ ] Verify Cefrium artifact resolution, adapter integration, Activity recreation, process lifecycle, private keeper behavior, and renderer recovery.
- [ ] Verify Android compatibility on the agreed supported API/device range.

### Functional, lifecycle, and isolation verification
- [ ] Verify core navigation, search-provider persistence, bookmarks, history, tab restoration, and renderer recovery.
- [ ] Verify profile isolation across cookies, storage, service workers, history, permissions, Rust networking, downloads, temporary files, and profile deletion.
- [ ] Verify private-session lifecycle, whole-session clearing, private download consent/staging, and absence of persistent private metadata.
- [ ] Verify permissions, content filtering, site exceptions, site-data inventory, and cookie metadata-only inspection.

### Download and torrent verification
- [ ] Verify regular downloads: single stream, segmented range, unsupported range, invalid/missing validators, changed content, redirects, cancellation, pause/resume, retry, disk-full, process death, and publication failure.
- [ ] Verify authenticated and unauthenticated download behavior, Android trust store, user certificates, proxy behavior, and safe Cefrium fallback/ownership boundaries.
- [ ] Verify acceleration on/off and independent HTTP/torrent concurrency behavior.
- [ ] Verify torrent magnet/file ingestion, peer concurrency, fast-resume, seeding limits, folder publishing, and Android background restrictions.
- [ ] Verify JobScheduler/foreground-service execution, notification behavior, system stops, and process recovery on API 29–35+.

### Media, advanced features, security, and performance
- [ ] Verify Chromium media-session integration and approved Rust playlist/manifest processing.
- [ ] Verify split-window navigation, lifecycle, renderer failure, profile isolation, and memory budget.
- [ ] Complete security/privacy and network-leak review.
- [ ] Complete dependency/license review and update third-party notices.
- [ ] Profile CPU, RAM, startup, page-load, transfer throughput, thermal behavior, and battery use.
- [ ] Update every completion status from observed results, not source presence alone.
- [ ] Complete release packaging and release documentation only after verification passes.

**Exit criteria:** A stable release candidate meets documented functional, performance, compatibility, privacy, security, and lifecycle requirements. No feature is marked complete solely because source code exists.
## Stage 6 — Native transfer admission and teardown gate (2026-12-26)
- Added an admission lock and explicit profile/private-context gates to `NativeHttpDownloadManager`. A start racing with teardown is either registered before the gate closes and included in the drain, or rejected after the gate closes.
- Profile deletion can now call `blockProfileAndDrain(profileId)` before deleting profile-owned data. The profile remains blocked if the drain times out; `unblockProfile(profileId)` is reserved for an aborted deletion where the profile remains usable.
- Private-context deactivation closes admission before cancel/drain. Private checkpoints are cleared only after the drain succeeds; on timeout, admission remains closed and checkpoint state is retained rather than being cleared while a worker may still use it.
- This lifecycle gate is now used by coordinator integration, profile deletion and private-context teardown. Native transfers are active in source for eligible GET requests; runtime behavior remains unverified. No builds or tests were run.

## Working rules

- Inspect exact current source before every implementation change.
- Preserve the original product requirements and established behavior unless a revised architecture requires a change; explain the reason.
- Prefer minimal, evidence-based changes over speculative abstractions.
- Keep Kotlin responsible for Android UI/platform lifecycle, tabs, profile registry, Android APIs, and browser-engine adaptation.
- Keep Rust platform-independent where practical; use direct JNI for Kotlin–Rust communication. Do not substitute UniFFI without explicit approval.
- Keep Cefrium types inside the engine adapter and browser page networking/playback inside Chromium unless an explicitly approved integration changes that boundary.
- Preserve one shared tab collection and explicit profile ownership; never use a global mutable active-profile value in Rust.
- Keep the shared Download Acceleration setting user-facing and let HTTP and torrent engines apply it through their own concurrency models.
- Retain libtorrent4j unless measured evidence supports replacing it.
- Do not add Tor during this implementation pass.
- Keep source, ADRs, architecture, roadmap, changelog, and third-party notices synchronized.
- Do not run builds or tests until Stage 8.
- Do not mark a feature complete based only on source implementation.


## Cefrium maintenance update — 2026-12-26

- Updated the SDK and `com.cefrium` Gradle plugin together from 0.23.0 to 0.24.0, keeping the existing engine-neutral adapter and not adopting new extension or isolated-world features.
- Official release notes list no breaking changes to the existing public APIs used by the audited adapter. The published 0.24.0 dependency inventory lists Guava 33.7.2-jre; the plugin enforces Guava 31 or newer. The app's direct catalog has no Guava override.
- Actual Gradle resolution, adapter compilation, artifact integrity, and package-size impact remain unverified. No build or test was run; these remain Stage 8 checks.


## Stage 0 dependency-license inventory checkpoint — 2026-12-26
The direct dependency manifests and existing notices were reconciled. `docs/THIRD_PARTY_NOTICES.md` now records the direct AndroidX runtime dependencies, Android Gradle Plugin build tooling, libtorrent4j artifacts, and direct Rust crates with their declared licenses. This is a manifest-and-published-metadata inventory only.

The inventory must not be marked complete yet. Open evidence includes:

- Resolved Gradle release runtime graph and its transitive license/notice data.
- Exact license-file retention and full expression review for the target-filtered Cargo.lock package set; the metadata report is generated and uncommon expressions have targeted upstream review.
- Correlate the inspected libtorrent4j 2.1.0-39 ABI ELF symbols/source paths with all configured static components and notices; binary hashes, architectures, build IDs and dynamic dependencies are recorded.
- Correct the Cefrium 0.24.0 SPDX SBOM's unresolved IDs and component-coverage limitation; the exact NOTICE, SBOM, signed checksum manifest, signature and SDK AAR checksum are verified and retained.
- Caspian is currently intended for personal use only. Written H.264/AAC patent clearance for the standard SDK is deferred until public distribution is being considered; at that point reassess the actual territories and distribution model. Public-source research does not establish Caspian's legal coverage.

Stage 8 has completed metadata-only Gradle dependency resolution for the selected 145-coordinate release/debug graphs, regenerated the lockfile, pruned five excluded components from SHA-256 verification metadata, extracted POM license metadata for all 145 coordinates (140 declared; five manually verified), and inspected 134 binary JAR/AAR artifacts to extract 36 non-empty embedded notice/license files. A provisional SPDX 2.3 dependency-inventory SBOM contains 145 Gradle coordinates and 119 Cargo Android-target registry packages (266 packages including Caspian and the Chromium engine); its internal relationship checks and SPDX Tools 0.8.3 validation passed. It is explicitly not a final built-APK SBOM and does not claim exact Cargo/native linkage. Remaining work includes manual review/reconciliation of the 36 extracted notice texts, runtime applicability of Google/ML Kit terms, native object-level correlation, final notices, and authorized runtime/build verification. PGP publisher-key auditing remains conditional on future public distribution. No Android/Rust compilation, APK packaging, or application tests have been run. Stage 8 build/test restrictions remain unchanged.


## Stage 0 native torrent dependency trace — 2026-12-26

The libtorrent4j 2.1.0-39 source revision and nested source references have been traced and documented in `docs/THIRD_PARTY_NOTICES.md`. Exact references now include libtorrent4j commit `da7d2403f06a0939bc2c51a88e67a6c4a85512ef`, libtorrent `24a3adf35d3e689bde700371337aad61b160bafa`, libdatachannel `a4d3211da33bc1114ae50d2dd12f4186b67aaba4`, plus the pinned libdatachannel submodules.

The source licenses identify MPL-2.0 for libdatachannel and libjuice, BSD-style terms for libtorrent and usrsctp, MIT for plog and nlohmann/json, and BSD-style terms for libsrtp. OpenSSL 3.5.5 and Boost 1.90.0 are recorded from the exact release changelog.

The pinned source recipe establishes the intended static-link relationships and disabled media/WebSocket/libnice features. The exact published ABI JARs have since been downloaded and their ELF metadata inspected; only Android system libraries appear as dynamic dependencies. Source-path strings corroborate Boost, OpenSSL 3.5.5, libjuice and usrsctp in the binaries. This still does not prove every object file or all MPL-covered component boundaries; correlate the full symbol tables and verify corresponding-source delivery before closing native compliance.


## Stage 0 Cargo transitive license metadata workflow — 2026-12-26

Added a GitHub Actions workflow at `.github/workflows/cargo-license-inventory.yml`. It uses the pinned Rust 1.85.1 toolchain and `cargo metadata --locked --format-version 1` to produce a complete locked registry-package metadata snapshot and a Markdown grouping by declared license expression. It commits the generated Markdown report to `docs/reports/cargo-dependency-licenses.md` on `main`. The first metadata pass resolved 157 registry packages with zero packages missing both `license` and `license_file` metadata. Artifact upload failed because the repository's Actions storage quota was exhausted; the workflow now commits the report instead. The corrected run succeeded and the report is committed at `docs/reports/cargo-dependency-licenses.md`. License-text and expression review remains open.

This is metadata extraction only; it does not compile or test Rust or Android code and does not run Gradle. The generated report must still be reviewed for missing/ambiguous license declarations and compared with each crate's actual license files before the Cargo portion of the inventory can be closed.


## Stage 0 target-specific Cargo license metadata — 2026-12-26

- Updated `.github/workflows/cargo-license-inventory.yml` to run locked Cargo metadata separately for `aarch64-linux-android`, `armv7-linux-androideabi`, and `x86_64-linux-android`.
- Successful workflow run `51981859364` generated and committed `docs/reports/cargo-dependency-licenses.md`: arm64-v8a 118 packages, armeabi-v7a 118, x86_64 119; zero packages missing both license expression and license-file metadata for each target.
- This closes the target-specific Cargo metadata-generation step only. It does not validate all SPDX expressions or license texts, prove final Rust linkage, cover Gradle/native third-party binaries, or establish legal compliance. Targeted reviews of uncommon expressions are documented; exact archive license retention and final linked-component reconciliation and manual review of extracted Gradle runtime notices remain open. Libtorrent ABI binaries and Cefrium release assets are now inspected/verified, but native object/source correlation, the Cefrium SBOM defect and codec patent clearance remain open.
- Metadata-only workflow; no Gradle task, build, Rust compilation or test was run. Stage 8 restrictions remain unchanged.


## Stage 0 Rust license-expression follow-up — 2026-12-26

Reviewed the five slash-form labels in the target-filtered Cargo report. Upstream package documentation confirms the dual-license intent for `cesu8 1.1.0`, `jni 0.21.1`, `serde_urlencoded 0.7.1`, `same-file 1.0.6`, and `walkdir 2.5.1`; the package-specific interpretation and source references are recorded in `docs/THIRD_PARTY_NOTICES.md`. `cesu8` also identifies adapted Rust standard-library code and a `LICENSE-RUST.txt` notice that must be retained. This is a targeted expression-meaning review, not a complete audit of all crate license texts or an SPDX validation of the report. Exact license files from the locked archives and all remaining expressions still require review.


## Stage 0 libtorrent4j Android build-recipe trace — 2026-12-26

Inspected the exact libtorrent4j 2.1.0-39 release source and pinned libtorrent/libdatachannel build files. The Android Dockerfile pins NDK r29, Boost 1.90.0 and OpenSSL 3.5.5; per-ABI scripts build `libtorrent4j.so` for armv7, arm64 and x86_64 (the source Dockerfile also prepares x86 OpenSSL). The wrapper Jamfile requests static libtorrent, OpenSSL crypto and WebTorrent; libtorrent's Jamfile requests static try_signal and libdatachannel; libdatachannel's Boost.Build Jamfile disables media/WebSocket/libnice, uses OpenSSL, and links static usrsctp and libjuice. The detailed evidence is in `docs/THIRD_PARTY_NOTICES.md`.

This narrows the native dependency set substantially and distinguishes the actual Boost.Build recipe from generic CMake defaults (in particular, the recipe disables media, so do not assume libsrtp is included). Later Stage 0 follow-up verified the exact try_signal submodule pin/license and mapped libtorrent file-specific notices to the configured Android source lists. The published ABI binaries have since been inspected; exact object-level correlation and MPL corresponding-source delivery remain open. No build or test was run.


## Stage 0 artifact verification and compliance follow-up — 2026-12-27

- Added `.github/workflows/verify-third-party-release-artifacts.yml`. The workflow is metadata/artifact inspection only: it downloads official release artifacts, verifies signatures/checksums, extracts published native ABI libraries and inspects ELF metadata/symbols. It does not invoke Gradle, compile Rust, build Android, or run tests.
- Cefrium 0.24.0: the exact upstream NOTICE, SPDX SBOM, SHA256SUMS and detached signature were retrieved from Codeberg and retained unchanged under `docs/third-party/cefrium/0.24.0/`. GnuPG verified the signature against primary fingerprint `2A84 0ED0 0DE6 69F4 219B 8B33 02A7 9E3B 8215 1695`. The standard SDK AAR downloaded from the official release endpoint matches the signed SHA-256 manifest.
- The Cefrium SPDX file is not a complete bundled-component SBOM: it contains one Chromium package record, zero file records and explicitly says bundled third-party components are omitted because their versions are unknown and are instead listed in the NOTICE. The NOTICE contains 327 license-notice sections. The SPDX file also references undefined ID `SPDXRef-Package-Chromium` in both `documentDescribes` and a `CONTAINS` relationship; the declared package ID is `SPDXRef-Package-chromium-engine`. Preserve the signed file unchanged and request a corrected SBOM from upstream. The exact structural review is recorded in `docs/reports/cefrium-0.24.0-spdx-review.md`.
- libtorrent4j 2.1.0-39: the published Maven Central ABI JARs for armeabi-v7a, arm64-v8a and x86_64 were downloaded and their native ELF files inspected. All are the expected architecture, are not stripped, and dynamically depend only on `libdl.so`, `libm.so` and `libc.so`. SHA-256 values and build IDs are recorded in `docs/reports/libtorrent4j-2.1.0-39-abi-inspection.md`. Embedded source-path strings include Boost.Asio/Beast/JSON, OpenSSL 3.5.5, libjuice and usrsctp source trees. This corroborates the pinned upstream static build recipe but does not prove every object-file inclusion or the precise boundaries of all MPL-covered components.
- Cargo metadata expression review has been extended beyond the five slash-form labels to Unicode-3.0, ring's Apache-2.0 AND ISC, CDLA-Permissive-2.0, and multi-option Zlib/MIT/Apache expressions. The targeted findings and exact notice implications are in `docs/THIRD_PARTY_NOTICES.md`. The metadata-only workflow fetched the exact locked crate sources and retained 210 license/notice files for all 119 Android-target registry packages, with zero packages missing a matching file. The archive is `docs/third-party/cargo-android-license-files.tar.gz`; its per-package manifest and SHA-256 hashes are in `docs/reports/cargo-license-files-manifest.md`. A metadata-only workflow extracted the archive and verified all 210/210 manifest entries with zero missing files or hash mismatches; it also inspected the exact nested `tracing-core 0.1.37/src/spin/LICENSE` text (see `docs/reports/cargo-license-archive-verification.md`). The crate archive for jni-sys-macros 0.4.1 omitted its license files; the exact upstream MIT/Apache texts from the matching jni-rs/jni-sys commit are retained separately and included in the archive. Manual legal review, final linked-component reconciliation and Gradle runtime inventory remain open.
- H.264/AAC research is documented. Caspian is currently intended for personal use only, so written patent-clearance confirmation is deferred until public distribution is considered. At that point, reassess the actual territories, distribution model and selected Cefrium SDK; no codec variant change was made.
- No Gradle dependency resolution, Gradle wrapper invocation, build, Rust compilation or tests were run. Stage 8 remains deferred.

### Stage 8 dependency and notice inventory follow-up — 2026-12-27

- [x] Confirm the selected five GMS-backed browser capabilities remain resolved in both release and debug graphs after excluding Play Core and Digital Credentials.
- [x] Regenerate the Gradle dependency lockfile for the 145-coordinate graph and remove the five excluded components from SHA-256 verification metadata.
- [x] Extract POM license metadata for all 145 resolved runtime coordinates and manually verify the five POM omissions.
- [x] Inspect 134 resolved non-Cefrium binary JAR/AAR artifacts and extract 36 non-empty embedded text notice/license files; retain report and archive.
- [x] Decide the current Gradle publisher-verification policy: retain SHA-256 checksums, keep PGP verification disabled pending a bounded trusted-key review, and document the evidence boundary in `docs/reports/gradle-publisher-signature-policy.md`.
- [ ] If public distribution is considered, audit `.asc` signature availability and verify publisher key fingerprints before enabling narrowly scoped PGP trust.
- [ ] Review the extracted notices against the resolved package list and Cefrium's signed NOTICE/SBOM; extraction counts alone do not establish completeness.
- [x] Generate and validate Caspian's provisional SPDX 2.3 dependency-inventory SBOM from the Gradle and Cargo metadata inventories. The refreshed 266-package document passed internal ID/relationship checks and SPDX Tools 0.8.3 validation after the 36-file embedded-notice inventory refresh (source digest `36e19d7fb28acc7f6c97916c38b215c024d0a05dd5fea94c3441c95fabe5b8b6`). It includes the Chromium engine root, and clearly separates resolved Gradle/Cargo metadata from native components supported only by supplementary ABI/source evidence; it is not a final built-APK SBOM.
- [ ] Reconcile native linked-component candidates and exact source/notice mapping; current ELF symbols and source-path strings are not object-level proof.
- [x] Complete the bounded POM/source-based review of the 20 Android SDK License and 3 ML Kit Terms entries; record the exact coordinates and applicability limits in `docs/reports/google-sdk-terms-review.md`.
- [ ] Verify runtime applicability of Google/ML Kit terms (including ML Kit initialization/metrics behavior) and complete final linked-component/license election reconciliation.
- [ ] Complete authorized reproducible build, ABI packaging, runtime, security and performance verification. No compilation, APK packaging or app tests have been run in the current metadata-only work.


### Stage 8 embedded notice text review — 2026-12-27

- [x] Retrieve and text-inspect all 21 unique notice payloads retained from the 36 non-empty embedded JAR/AAR notice files. Record SHA-256-to-coordinate mapping and individual license/notice conditions in `docs/reports/gradle-runtime-notice-review.md`.
- [x] Identify higher-attention license texts in Google notice catalogs (GPL-2.0, LGPL-2.1, EPL-1.0, NPL-1.1) and distinguish notice-text presence from proof of linked code. No dependency was removed or changed based on a notice marker.
- [ ] Trace generic/blank `Files:` copyleft sections to exact artifacts and binary objects; preserve upstream notice payloads until scope is established.
- [ ] Validate Google/ML Kit SDK terms against actual engine runtime initialization, API use and metrics behavior.
- [ ] Reconcile the final merged APK's packaged notices and native objects with Gradle/Cargo inventories and Cefrium's signed upstream notice material after Stage 8 build authorization.
- Review status is text-level and evidence-bounded, not legal clearance. Caspian remains intended for personal use; reassess recipient-facing distribution obligations if that intent changes.


### Stage 8 Google notice-catalog provenance — 2026-12-27

- [x] Download and SHA-256 verify the 12 Google AARs whose embedded notice catalogs contain high-attention license texts.
- [x] Inspect `third_party_licenses.json` offset mappings: GPL/LGPL/EPL/NPL/MPL text is indexed under J2ObjC/Kotlin notice records; Kotlin paths include compiler/build-tool artifacts, and some file mappings remain blank.
- [x] Inspect nested `classes.jar` paths and class constants for J2ObjC/ICU/jsr166/DOM/SAX/Kotlin compiler/Trove/Rhino/GWT/ASM/Eclipse candidates. No candidate matches were found; Protobuf class constants were found and align with the Protocol Buffers notice record.
- [ ] Correlate any potentially relocated/obfuscated/native components and final merged APK contents after Stage 8 build/runtime authorization. Absence of class-name strings is not proof of absence.
- Preserve upstream notice catalogs; do not remove dependencies or notices based on catalog strings alone. See `docs/reports/google-notice-artifact-provenance.md`.