# Architecture reset source audit

**Status:** Historical initial inventory followed by bounded source audits for Stages 1–7. Those scoped audits are complete at source level; this is not a claim that every repository file has received an exhaustive line-by-line audit. Later sections below preserve historical findings and subsequent corrections. The Gradle wrapper, Cargo.lock, paired Cefrium 0.24.0 SDK/plugin, native download integration, permission cancellation fixes, profile deletion coordination, and source archive verification supersede several earlier observations. Stage 8 build/runtime verification and final dependency/license reconciliation remain open.  
**Baseline:** main at commit bfdf0a1bb1393c078b41cb7a7bd5154b0059280b, before the reset documentation commits.

This audit records observed source ownership, not runtime correctness. No builds or tests have been run.

## Repository findings

- The original repository had one Android Gradle module (:app), 33 Kotlin source files, XML layouts, Cefrium 0.23.0, and libtorrent4j 2.1.0-39.
- There were no .rs files, Cargo manifest, Rust toolchain file, native Rust build integration, JNI bridge, or UniFFI setup.
- Regular browser downloads were initiated and observed through Cefrium's profile download APIs. Kotlin coordinated destinations, staging, records, and publishing; no Rust HTTP downloader existed.
- Torrent transfers were implemented in Kotlin around libtorrent4j's Java API and native artifacts.
- Browser media playback remained inside Cefrium with its native Android media-session integration.
- The profile registry and tab workspace were Kotlin-owned. Tab records carry profile IDs; split view uses the shared tab workspace.
- The Cefrium adapter was already separated from the app-owned browser-engine interface.

## Initial file classification

| Existing source | Initial disposition | Reason / required follow-up |
|---|---|---|
| BrowserEngine, BrowserSession, engine API models | Retain as candidates | App-owned browser boundary is useful; audit Android types and future profile/network policy. |
| CefriumBrowserEngine, CefriumBrowserSession | Adapt | Keep all Cefrium-specific types and lifecycle calls isolated; verify API/runtime later. |
| BrowserSessionManager | Retain/adapt | Kotlin owns Activity/View lifecycle; audit session/profile identity and resource policy. |
| BrowserProfileStore, TabWorkspace | Retain/adapt | Correct ownership direction; strengthen stable profile identity and cross-layer isolation. |
| BrowserDownloadCoordinator, DownloadFileStore | Adapt | Kotlin should retain Android destination, SAF/MediaStore, consent and lifecycle; transfer bytes move to Rust. |
| TorrentEngine, torrent store/publisher/scheduler/services | Retain behind contract initially | Existing libtorrent4j implementation is a source candidate; compare alternatives only with measured evidence. |
| BrowserPreferences, search, permission and history stores | Retain/adapt | Kotlin-owned preferences and Android/browser policy; ensure all state is profile-scoped. |
| MainActivity, SettingsActivity, BrowserMotion, XML layouts | Retain/adapt | Kotlin/native Views remain required; audit responsibilities and keep Rust out of UI. |

## Immediate migration implications

1. Regular HTTP/HTTPS download execution must move from Cefrium's direct file-download path to an Caspian-owned request/transfer flow backed by Rust. Cefrium should continue to report download intent/metadata through the adapter; Kotlin should own consent and destination selection; Rust should own the transfer.
2. The torrent subsystem must remain behind an app-owned interface so the shared acceleration preference can tune torrent concurrency without coupling Settings to libtorrent4j.
3. Every transfer must carry an explicit profile identity and operation identity. Private transfers must remain ephemeral and must not persist private metadata.
4. Browser page traffic should remain in Chromium unless a separately approved feature requires a different route. Rust's download networking must not silently become a global proxy for all browser traffic.
5. No existing source should be removed until the complete audit maps its callers, persistence formats, lifecycle, and user-visible behavior.

## Audit still required

- Full MainActivity/SettingsActivity responsibility and state-flow audit.
- All profile-scoped stores and deletion lifecycle.
- Permission prompts and Cefrium callback lifecycle.
- Regular download callback, resume semantics, and private staging behavior.
- Torrent session lifecycle, native ABI packaging, fast-resume, seeding, and background jobs.
- Ad/tracker list network behavior and its relationship to profile policy.
- Split view and private-context keeper memory/session budget.
- Existing dependency versions, licenses, Gradle/AGP constraints, and CI setup.


## Current reset audit pass

**Current source snapshot:** `main` after the consolidated roadmap and architecture-decision alignment commits.  
**Audit depth:** Repository inventory and targeted source inspection; the complete Kotlin/UI/store/manifest file-by-file audit is still pending.  
**Verification:** Source inspection only. No build or test commands were run.

### Confirmed current source state

| Area | Observed source state | Audit disposition |
|---|---|---|
| Android project | One `:app` module, Kotlin, native Views/XML, manifest and resources are present. | Retain; finish toolchain and lifecycle audit. |
| Gradle wrapper | `gradlew`, `gradlew.bat`, wrapper JAR and `gradle/wrapper/gradle-wrapper.properties` are absent from the repository tree. ADR 0004 already records that the wrapper is not included. | Outstanding Stage 0 setup task; add only from the pinned Gradle distribution and verify in Stage 8. |
| Gradle native build | `:app:preBuild` invokes pinned cargo-ndk targets for arm64-v8a, armeabi-v7a and x86_64, builds `caspian-jni` in release mode, and writes generated libraries under `app/src/main/jniLibs`. Generated libraries are git-ignored. | Present in source; inspect variant/build-cache behavior during the build-system audit. No build validation yet. |
| Rust workspace | Root Cargo workspace contains `caspian-core`, `caspian-net`, and `caspian-jni`. Rust 1.85.1 and Android targets are pinned. | Retain; compile and ABI verification deferred to Stage 8. |
| Kotlin/JNI boundary | Kotlin bridge declarations match the Rust JNI exports and expose API handshake, HTTP open/status/final URL/allowlisted response-header/read/cancel/close. HTTP open accepts one optional request-scoped Cookie value separately from ordinary headers. | Retain; JNI signature and lifecycle verification deferred to Stage 8. |
| Native runtime | Startup performs a compatibility handshake on a daemon thread. Tokio runtime and Reqwest client are lazily initialized on the first native HTTP request. | Retain; thread/cancellation/error behavior needs integration review. |
| Rust HTTP transport | Async GET/HEAD, HTTP(S)-only URL validation, bounded headers, TLS defaults, cancellation and streamed body reads are present. One optional request-scoped Cookie header is supported separately from ordinary headers; automatic redirects are disabled and only allowlisted response metadata is exposed. No cookie jar, credential store or disk cache exists. | Retain as a primitive; not yet a complete download manager. |
| Browser engine | App-owned `BrowserEngine` interface and isolated Cefrium adapter/session classes are present. | Retain/adapt; audit all Cefrium API calls and Activity/View lifecycle. |
| Downloads | Cefrium still owns regular download execution. Kotlin coordinator chooses staging paths, observes records and publishes through MediaStore/SAF. The engine-neutral request now carries profile identity and a URL-scoped cookie provider bound to the originating Cefrium profile; Rust remains unconnected to the transfer flow. | Adapt in Stage 6 after completing the approved authentication, lifecycle and transfer contracts. |
| Profiles | Kotlin profile IDs use the same allowed character set, maximum length and reserved `null` rejection as Rust `ProfileId`. Generated IDs are `profile_` plus a hyphen-free UUID. | Retain; audit deletion and per-profile state ownership across every subsystem. |
| Torrent | Kotlin/libtorrent4j engine, store, publisher, scheduler, job service and foreground-service source remain present. | Retain behind the Caspian-owned contract; audit native ABI and background lifecycle. |
| Architecture decisions | ADR 0024 previously said bridge technology was open despite ADR 0011 accepting direct JNI. ADR 0024 has now been corrected to match the accepted direct-JNI decision and current crate layout. | Documentation conflict corrected. |

### Confirmed migration boundary

The current regular-download path remains Cefrium -> Kotlin staging/coordination -> Android destination publishing. The Rust HTTP transport is still independent of this path. The user approved a request-scoped, in-memory, profile-bound cookie bridge; the engine-neutral provider, JNI Cookie argument, redirect-disable behavior, response metadata allowlist and Kotlin redirect resolver now exist in source. Moving transfer execution still requires profile/private operation identity, destination/staging integration, pause/resume/cancel semantics, profile-scoped stop/reject-new-work and drain behavior, and coordinator integration of the standalone safe segmented assembler. Do not replace the current path until these are implemented.

### Remaining Stage 0 audit work

- Complete file-by-file responsibility and caller audit for MainActivity, SettingsActivity, browser session management, profile/store classes, permission flows, torrent lifecycle and all UI resources.
- Reconcile the accepted Android baseline with current AGP/Gradle/JDK/SDK and Cefrium requirements using authoritative dependency documentation; do not infer compatibility from version strings.
- Review Gradle task inputs/outputs, native ABI packaging, cargo-ndk discovery and reproducibility.
- Complete dependency/license and third-party-notice review.
- Update the audit classifications only after each source area has been inspected; do not treat this inventory as a completed audit.


### UI and session orchestration inspection

| Source | Observed responsibility | Initial disposition |
|---|---|---|
| `MainActivity.kt` | 1,694 lines; owns Activity lifecycle, tab activation/overview, split-view rendering, navigation, content protection actions, website permission prompts, regular download consent/list/actions, torrent import/list/actions, and recovery UI. | Retain behavior; continue tracing lifecycle/callback ownership. Do not split or rewrite solely because of file size. Any extraction must have a concrete ownership benefit and preserve current behavior. |
| `SettingsActivity.kt` | 758 lines; owns profile management, search provider, site data/cookies, permissions, torrent seeding policy, content protection, appearance and toolbar customization. | Retain behavior; audit persistence and profile scoping. Avoid broad UI refactor during architecture migration. |
| `BrowserSessionManager.kt` | Process-owned LRU session cache; Activity/View operations are documented as main-thread-only; supports private-context keeper and two-session split mode. | Retain/adapt; inspect all attach/detach/eviction paths and ensure listeners do not retain destroyed Activities. |
| `BrowserEngine.kt` and Cefrium adapter | App-owned engine contract includes sessions, downloads, site data, cookies, profile deletion and download controls; Cefrium types remain in adapter implementation. | Retain boundary; review callback threading and API compatibility during Stage 2/8. |
| `BrowserProfileStore.kt` and Rust `ProfileId` | Kotlin and Rust accept the same 1–64 ASCII alphanumeric/underscore/hyphen profile ID format and reject the reserved string `null`. Generated IDs conform. | Retain; complete cross-store deletion and isolation audit. |

The UI classes are large, but size alone is not evidence that a rewrite or new module is needed. Keep the current single app module and extract only when a clearly bounded owner or lifecycle requires it.


### Profile deletion, regular downloads, and torrent lifecycle inspection
**Profile deletion**
- `BrowserProfileStore.remove()` removes the profile registry entry and resets the selected profile to Default when needed. It does not itself delete engine or subsystem data.
- `SettingsActivity.deleteProfile()` refuses deletion while a normal tab references the profile or `BrowserDownloadCoordinator.hasActiveDownloads()` reports an `IN_PROGRESS` record. It then calls `BrowserSessionManager.deleteProfile()` (delegating to `CefriumProfile.delete()`), removes the profile registry entry, and clears profile preferences, website permissions, and browser data.
- The active-download guard checks only the `IN_PROGRESS` state. Paused or interrupted downloads are not part of that guard; their behavior when the Cefrium profile is deleted remains an engine-contract question requiring Cefrium documentation/runtime verification.
- `BrowserDownloadCoordinator.removeProfile()` closes the profile's observer subscription and drops its in-memory records, but the Settings deletion path does not call it directly. Normal profile synchronization removes stale subscriptions/records on a subsequent coordinator sync. This is a cleanup-order gap to resolve before changing download ownership.
- Torrent records and their staging/resume files are app-wide: `TorrentRecord` has no profile ID, and `TorrentStore` uses one application-level preference store and one shared staging root. Profile deletion therefore does not currently delete or reassign torrent records.
- Rust operation identity exists as a core primitive, but no profile-deletion cancellation/ownership integration is present in the current download path.

**Regular download lifecycle**
- Cefrium's download callback is surfaced by `CefriumBrowserSession` as an app-owned `BrowserDownloadRequest`. `MainActivity` handles consent/destination selection; `BrowserDownloadCoordinator.beginDownload()` creates a staging path and records the destination before calling the Cefrium callback's `allow(path)`.
- Cefrium remains the transfer executor and source of download state. `CefriumBrowserEngine` maps Cefrium download records and delegates pause/resume/cancel/remove to the matching Cefrium download object.
- On completion, the coordinator publishes the staged file to MediaStore Downloads or the selected SAF URI on a publisher executor. Cancellation discards the staging file. Private transfers use in-memory destination tracking and private staging names; ending private context discards un-published private staging, and startup cleanup removes leftover private staging files.
- The coordinator stores normal destinations and names in SharedPreferences keyed by staging path. The transfer itself is still profile-scoped through Cefrium's profile APIs, but the Rust HTTP transport has no cookie/authentication integration and is not used by this flow.
- Resume behavior is currently Cefrium's `pause()`, `resume()`, and `canResume()` contract; no app-owned checkpoint or Rust resume implementation exists. Exact persistence and restart guarantees are not established by source inspection alone.

**Torrent lifecycle**
- `CaspianApplication` lazily owns one process-level `TorrentEngine`, one `TorrentStore`, and one publisher. `TorrentEngine` owns one libtorrent `SessionManager`; normal session mutations are serialized on a single worker, with a separate single-thread publisher executor.
- `TorrentStore` persists source, state, progress, metadata path, resume-data path, destination tree, seeding counters, and publication state. Resume metadata and torrent metadata are written atomically. Native handles are not persisted; they are recreated from saved metadata/resume data when records are queued.
- The engine saves resume data on Activity pause and UI-hidden memory pressure, and on explicit/background interruption paths. Resume snapshots are debounced at 15 seconds. The source does not establish a guaranteed final checkpoint after abrupt process death.
- On Android 14/API 34 and newer, the scheduler attempts a user-initiated job; older versions or scheduling failure use a foreground data-sync service. Job/service interruption pauses active handles and requests resume data. A user-paused torrent is resumed explicitly from the UI.
- Completed payload publication is asynchronous and tracked separately from transfer state. Torrent removal waits for libtorrent's removal alert when a handle is active, then removes persisted metadata and optionally payload data.
- The engine's active-transfer predicate includes queued/adding/downloading records and seeding/finished records while seeding is enabled. Background job/service monitors use that predicate to stop when no active transfer remains.

**Audit implications**
- Before regular downloads move to Rust, define the exact policy for deleting profiles with paused/interrupted/completed downloads and ensure observer/record/destination metadata cleanup is immediate and deterministic.
- Keep torrent ownership app-wide unless a separate product decision explicitly introduces profile-scoped torrent records; do not infer profile ownership from the active browser tab.
- Preserve Cefrium pause/resume behavior until equivalent Rust transfer persistence, cookies/authentication, cancellation, and Android publishing semantics are specified and verified.
- No implementation changes or builds/tests were performed during this inspection.


### Profile data stores and Android torrent declarations

- `BrowserPreferences.removeProfile()` removes profile-specific search, appearance, toolbar, ad-blocking, and exception keys. Torrent seeding preferences are global and are not removed with a browser profile.
- `BrowserPermissionStore.deleteProfile()` removes persisted permission entries with that profile's key prefix. Private permission decisions are held separately in memory and are cleared when private context ends.
- `BrowserDataStore.deleteProfile()` transactionally removes that profile's bookmarks and normal-browsing history.
- The profile deletion path therefore covers the inspected profile preference, permission, bookmark/history, and Cefrium profile stores. It does not cover torrent records, which are intentionally global in the current schema, or immediately invoke the download coordinator's profile cleanup method.
- The manifest declares the torrent JobService with `BIND_JOB_SERVICE`, a non-exported transfer action receiver, and a non-exported data-sync foreground service. It also declares `RUN_USER_INITIATED_JOBS`, `FOREGROUND_SERVICE`, and `FOREGROUND_SERVICE_DATA_SYNC`.
- Torrent publication copies completed files/directories to MediaStore Downloads or a selected document tree. The publisher tracks created destination entries and attempts to remove partial output if publication fails; the source staging directory remains owned by the store/removal lifecycle.

These are source-level observations. Android scheduling restrictions, Cefrium profile deletion semantics, and actual persistence across process death still require Stage 8 verification.


### Website permission callback and download storage audit

**Website permission flow**
- Cefrium permission callbacks are converted to engine-neutral `BrowserPermissionRequest` objects. The adapter tracks pending Cefrium request objects by identity and removes them on grant, deny, engine cancellation, renderer termination, session detach, and close.
- `MainActivity` resolves saved per-origin decisions first, then displays a prompt. Persistent ALLOW/BLOCK decisions are profile-scoped; private decisions are memory-only. Android runtime permissions are requested only when needed.
- Closing a tab dismisses its permission dialog and marks a matching pending Android permission request as canceled. Closing the private context clears private decisions.
- **Lifecycle risk identified for follow-up:** adapter-driven denial during `detachFromHost()` / renderer termination clears the adapter's pending-request map but does not notify the Activity through `onPermissionRequestCanceled`. If an Android runtime permission prompt is already outstanding, its callback may still see `PendingWebsitePermission.canceled == false` and attempt to grant the already-denied Cefrium request. This needs confirmation against Cefrium's one-shot request behavior and should be addressed before relying on Activity recreation/session-detach flows. No fix applied during this audit.
- The permission request model currently exposes unrestricted `grant()` and `deny()` closures; one-shot enforcement is delegated to the Cefrium request object rather than enforced by the app-owned wrapper.

**Download storage**
- Normal download destination URI and display name are persisted in SharedPreferences, keyed by the absolute staging path. The selected SAF write permission is retained before transfer and released after successful publishing or discard.
- Downloads staging lives under app-specific external Downloads storage, falling back to internal files storage. Completed files are copied to MediaStore or the selected SAF URI, then staging is deleted.
- Successful publication removes the remembered destination URI but intentionally retains the separate `#name` key: Cefrium download records continue to reference the staging path after the staged bytes have moved, and the Downloads list uses this key to display the original name. Native records also keep a process/history display-name copy.
- If a publisher copy fails, the staging file and remembered destination remain available for retry, while a partially created MediaStore item is deleted. SAF publication uses CreateDocument; on failure it now attempts to truncate the newly created URI with `wt` mode, without deleting the document, and retains the staged source. A provider may reject truncating mode; this requires Stage 8 provider verification.
- Private staging files are deleted on coordinator initialization and when private context ends, except paths currently marked as publishing. Private destination metadata remains memory-only.

### Native build task and reproducibility audit

- `:app:preBuild` depends on one `buildRustAndroid` Exec task. It invokes `cargo ndk` for arm64-v8a, armeabi-v7a, and x86_64, builds `caspian-jni` in release mode, and writes output to `app/src/main/jniLibs`.
- The task declares inputs for root `Cargo.toml`, `rust/**`, and `rust-toolchain.toml`, and declares the whole `jniLibs` directory as its output. The task does not explicitly declare Cargo.lock as an input; no root Cargo.lock is present in the inspected repository tree. Dependency resolution therefore is not fully locked by a committed workspace lockfile.
- The task assumes `cargo` and `cargo-ndk` are available on PATH. No explicit executable discovery or actionable missing-tool check is present in the task.
- All Android variants share the same native release output task, which is appropriate for the current single release native artifact, but variant-specific build behavior has not been verified.
- The generated `jniLibs` directory is git-ignored. No build was run, so task up-to-date behavior, ABI output contents, packaging, and reproducibility remain unverified.
- The repository currently has no Gradle wrapper files or wrapper properties. The AGP version is pinned in the version catalog, but the Gradle distribution version cannot be confirmed from a checked-in wrapper.

**Audit implications**
- Before modifying permission flow, verify Cefrium cancellation semantics and preserve immediate denial on detach/renderer loss while ensuring an outstanding Android permission callback cannot grant a stale request.
- Correct stale download display-name metadata cleanup as part of the narrowly scoped download-storage lifecycle work, not as a broad storage rewrite.
- Add and commit a Cargo.lock after dependency resolution is deliberately established; include it as a native task input and use locked dependency resolution. Do this as a planned build-system change, not during this source-only audit.
- Native build reproducibility still requires a pinned Gradle wrapper and documented cargo-ndk installation/version. Defer actual build validation to Stage 8.


### Dependency and third-party notice audit

- The version catalog declares eight direct Android runtime libraries: Cefrium SDK 0.23.0, libtorrent4j 2.1.0-39 plus its three Android ABI artifacts, and AndroidX AppCompat 1.7.0, MediaRouter 1.7.0, Core 1.16.0, and Browser 1.8.0. The Android Gradle plugin is pinned to 9.4.0.
- The Rust workspace has three local crates. External direct dependencies are JNI 0.21.1, Reqwest 0.12.24 with Rustls and streaming, Bytes 1.10.1, and Tokio 1.48.0 with explicitly selected runtime/time/network features. The Rust core crate has no external dependencies.
- Exact direct versions are pinned in Gradle's version catalog and Rust manifests. The repository has no Cargo.lock, so transitive Rust versions are not reproducibly fixed. No Gradle dependency lockfiles or dependency-verification metadata were found in the repository tree.
- `docs/THIRD_PARTY_NOTICES.md` documents EasyList/EasyPrivacy, libtorrent4j, Reqwest, Tokio, and Bytes. It explicitly leaves the transitive Rust license inventory pending.
- The notice file does not currently document Cefrium SDK licensing/redistribution terms or the full AndroidX/AGP and transitive Android dependency inventory. Confirm Cefrium's applicable commercial/open-source terms and the shipped native component notices before release. Do not infer the license from the Maven coordinate.
- The complete transitive license inventory cannot be established from manifests alone. It requires resolved dependency metadata (Gradle dependency report and Cargo.lock/license metadata), which is deferred until the approved build/verification stage.

### Content-filter subscription lifecycle

- `CaspianApplication.onCreate()` starts Cefrium's EasyList load and, from its callback, requests EasyPrivacy from `https://easylist.to/easylist/easyprivacy.txt`. The callback's result parameters are ignored; no app-level error reporting or retry policy is implemented in this call site.
- The app does not bundle or parse filter rules itself. Cefrium owns fetching/caching and applying the subscriptions. The source does not expose an Caspian-controlled refresh interval, background scheduler, cache expiry policy, or explicit readiness barrier before the first browser session.
- Per-profile ad blocking defaults to enabled and is stored in `BrowserPreferences`. Normal profiles store exceptions per profile. Private browsing forces blocking enabled and uses the in-memory `PrivateContentProtectionState`; exceptions are cleared when the final private tab closes or the Activity finishes.
- The browser adapter applies the profile's exception set when creating a session and applies enabled/disabled state to each browser. MainActivity reapplies these settings when activating normal/private tabs and both panes in split view.
- Audit disposition: retain Cefrium as the filter-list owner. Verify Cefrium's actual cache/update/error semantics from its authoritative API documentation or runtime evidence before designing a custom updater. Do not add an app-level scheduler or duplicate filter cache based only on the current call site.

### Split-view, private-context, and session-host lifecycle

- `TabWorkspace` persists normal tabs and the last selected normal tab. Private tabs are memory-only. Creating a private tab clears persisted split selection; split selection is rejected if either selected tab is private or if any private tab exists.
- `BrowserSessionManager` owns an access-ordered process-level session map. The default live-session budget is two. Normal split view keeps exactly two requested normal sessions and closes other cached sessions. Single-tab activation retains a bounded LRU cache.
- A private context creates a separate detached incognito keeper session. While it exists, page-session capacity is reduced to one; the active private page plus keeper consume the two-session budget. The keeper is closed when the final private tab closes. Split view is rejected while the keeper exists.
- Closing the private session closes its page sessions first, clears private tabs, permission decisions, pending private download consent, and private content-protection exceptions, then synchronizes the manager to close the keeper. Finishing the Activity closes all browser sessions and clears private workspace state. Configuration changes detach sessions and replace Activity listener delegates on reactivation rather than closing the process-owned sessions.
- The Cefrium session stores the Activity as a WeakReference and calls `browser.moveToActivity(newActivity)` when reattached to a different Activity. Session listener proxies are reset to a no-op delegate on detach/close and rebound on activation. This is consistent with avoiding a strong Activity retention path.
- `detachFromHost()` denies all pending Cefrium permission requests and clears the adapter's pending map, but it does not notify the Activity listener through `onPermissionRequestCanceled`. This confirms the previously identified stale Android-runtime-permission callback risk: an OS permission result already in flight may still be processed by Activity state that was not marked canceled. Keep this as an unresolved lifecycle issue until the callback is explicitly invalidated or Cefrium cancellation behavior is verified.- Audit disposition: preserve the current bounded session/keeper design. No source evidence justifies increasing the session budget or changing split/private behavior. Resolve permission callback invalidation before relying on detach/reattach through Activity recreation.


### Cefrium toolchain and license reconciliation

- The repository README records the intended baseline as JDK 25, Gradle 9.7.1, AGP 9.4.0, compile/target SDK 37, and min SDK 29. The app module uses compileSdk/targetSdk 37 and minSdk 29; the Cefrium plugin and SDK are both pinned to 0.23.0. The Gradle daemon's JDK and Gradle distribution are not enforceable from this repository yet because no wrapper is committed.
- Cefrium's official quickstart states JDK 25, Gradle 9.7.1, AGP 9.4, and compileSdk 37 are hard prerequisites for Chromium 152+ class-file version 69. The current `gradle.properties` already sets a 4 GB heap and AndroidX. App Java/Kotlin source compatibility targeting JVM 17 is separate from the Gradle daemon JDK requirement and is not by itself evidence of a conflict.
- AGP 9.4's official compatibility notes require Gradle 9.6 or newer and list JDK 17 as the AGP runtime minimum. Cefrium raises the effective project build-runtime requirement to JDK 25. The README's Gradle 9.7.1 baseline satisfies the documented AGP minimum, but it remains unverified until a wrapper is restored and the actual build is run in Stage 8.
- Cefrium's official policy identifies the SDK and Gradle plugin as LGPL-3.0-or-later; underlying CEF/Chromium code is BSD-3-Clause and carries additional third-party notices. Cefrium requires retaining copyright/license notices, publishing corresponding source for any modifications to Cefrium itself, keeping its library replaceable (including `libcef.so` as a separate file and its ProGuard rules), and not prohibiting reverse engineering of the library for debugging. The exact release NOTICE file must accompany the shipped app's notices. Caspian uses the standard `cefrium-sdk` variant, which includes H.264 and AAC; the royalty-free-only `cefrium-sdk-libre` is a distinct alternative. Any codec patent/distribution implications require separate release review.
- The current `docs/THIRD_PARTY_NOTICES.md` omits Cefrium's LGPL attribution, source tag, and release-specific NOTICE. This is a release documentation gap to close before distribution; do not change the selected SDK variant or codec policy as part of this audit.
- Official sources consulted: Cefrium Quickstart and adoption guide for build prerequisites; Cefrium Trademark & Forks policy and release verification guide for licensing/notices; Android Developers AGP 9.4 release notes for Gradle compatibility. These external requirements reconcile the baseline but do not replace Stage 8 build verification.

**Stage 0 status remains open.** The source audit now covers dependency declarations, initial notice gaps, filter-list call sites, and session/private/split lifecycle. Remaining work includes resolving the full transitive dependency/license inventory, obtaining the exact Cefrium 0.23.0 release NOTICE/SBOM, verifying Cefrium's filter cache/update behavior, finishing the remaining Android/engine source responsibility audit, and reconciling the checked-in toolchain files. No source implementation or build/test activity was performed.


### Download display-name metadata finding — correction

- A closer trace from `BrowserDownloadCoordinator.displayName()` through the download list shows that the separate `#name` preference is intentionally retained after successful publication. The coordinator still uses it to label the Cefrium download record in the UI after the staging file has been moved to MediaStore/SAF and the destination URI key has been removed.
- The UI removes that display-name key when the user explicitly removes a completed/canceled download record through `forgetRecord()`. Therefore the earlier observation that `forgetDestination()` leaves `#name` was not, by itself, a stale-metadata defect. Do not remove the name key on successful publication; doing so would lose the remembered display name for the download history row.
- A separate cleanup gap remains: profile deletion does not immediately call `BrowserDownloadCoordinator.removeProfile()`. That method closes the profile's observer and removes in-memory records, but the Settings deletion flow relies on a later coordinator synchronization. The profile deletion flow also does not explicitly reconcile retained download metadata/staging for paused or interrupted records. The exact product policy for those records must be decided before cleanup behavior is changed.


### Cefrium 0.23.0 release artifacts and filter-list behavior — external-source confirmation

- Cefrium's official verification guide identifies the exact release artifacts as `cefrium-sdk-0.23.0.spdx.json` and `cefrium-sdk-0.23.0-NOTICE.txt`, alongside `SHA256SUMS-0.23.0` and its detached signature. The checksum signature covers all release AARs, the SBOM, and NOTICE. The official release download base is `https://codeberg.org/cefrium/cef-android/releases/download/v0.23.0/`. The NOTICE/SBOM are published upstream but have not yet been copied into this repository or independently inspected in this audit.
- The source tag for the SDK version to cite in the app's notices is `https://codeberg.org/cefrium/cef-android/src/tag/v0.23.0`. The official attribution text and requirements are in Cefrium's policy. Before release, retain the actual version-specific NOTICE and include a verifiable artifact/checksum record; do not substitute a generic license summary for the release NOTICE.
- Cefrium's 0.23.0 ad-blocking guide documents that EasyList and custom EasyList-format subscriptions are downloaded at most once per day, cached in app files, and loaded from a copy younger than 24 hours. On fetch failure or invalid filter content, the last good copy is used. The callback runs on a background thread. The custom-list API has the same cache/update behavior. This resolves the previous uncertainty about whether Caspian needs its own refresh scheduler: it does not, based on the current integration.
- Caspian's `CaspianApplication.onCreate()` calls `downloadAndLoadEasyList` with a callback and then starts the EasyPrivacy custom-list load from that callback. It ignores the callback's rule count/error, so there is no app-visible telemetry, but Cefrium itself owns daily refresh and last-good fallback. Do not add a parallel scheduler/cache. If product requirements later need visible subscription status, that should be a narrowly scoped status surface rather than a duplicate updater.
- Sources: Cefrium 0.23.0 [Verify](https://cefrium.com/verify/), [Ad blocking guide](https://www.cefrium.com/guides/ad-blocking/), and [Trademark & Forks policy](https://www.cefrium.com/policy/).


### Browser-session permission cancellation — source-level lifecycle finding

- Follow-up against Cefrium's 0.23.0 public API documentation: `CefriumChromeClient.onPermissionRequest` explicitly allows answering later after asking the user; `onPermissionRequestCanceled` is documented for a request no longer wanted after page navigation, and answering that canceled request does nothing. This confirms Caspian must propagate cancellation to its pending UI/OS permission flow, but the public docs do not specify the effect of calling `grant()` after Caspian itself has already called `deny()`. Treat repeated-answer semantics as unverified; do not rely on it.
- API reference: https://www.cefrium.com/docs/com/cefrium/CefriumChromeClient.html


- Rechecked `CefriumBrowserSession.detachFromHost()`: it calls `denyPendingPermissionRequests()`, which denies every pending Cefrium request and clears the adapter's identity map. Unlike Cefrium's explicit `onPermissionRequestCanceled` callback, this local detach path does not call `BrowserSessionListener.onPermissionRequestCanceled`.
- `BrowserSessionManager.activate()` detaches the previously active tab when switching tabs. The listener proxy remains delegated to the Activity listener during this ordinary tab switch; only manager-wide host detachment replaces delegates with the no-op listener.
- `MainActivity` stores an in-flight Android runtime permission request in `pendingOsPermission`. Its result handler grants the website request if the Android permission is now present and the pending request's `canceled` flag is false. That flag is set by `onPermissionRequestCanceled`, not by the adapter's local detach denial.
- Consequently, if a website permission request is awaiting Android's runtime permission dialog and its tab is detached by an ordinary tab switch, the adapter denies and forgets the Cefrium request but the Activity-side pending request is not marked canceled. A later Android permission result can still enter the grant path and persist an ALLOW decision for a request already denied during detach. Whether Cefrium safely treats a subsequent grant as a no-op must be verified against the pinned 0.23.0 implementation/API; the Activity-side stale decision is independently visible in Caspian source.
- This is a targeted lifecycle defect candidate, not a reason to redesign permission handling. The likely minimal correction is to ensure every adapter-driven pending-request denial also invalidates/notifies the Activity request before the OS result can complete. Confirm Cefrium request one-shot semantics and cover tab-switch/configuration/renderer-termination paths before implementation. No fix applied in this audit.
- Relevant source files: `engine/cefrium/CefriumBrowserSession.kt`, `engine/BrowserSessionManager.kt`, and `MainActivity.kt`.

**Stage 0 status remains open.** This pass confirms a concrete permission-cancellation lifecycle gap in addition to the previously recorded profile-download cleanup question. No application source was changed and no build/test was run.


### Cefrium 0.24.0 update review — 2026-12-25

- The official Cefrium releases page now lists **0.24.0** (released 2026-12-24) as current, tracking Chromium 158.0.8127.108. Caspian has since moved the plugin and SDK together to 0.24.0, which tracks Chromium 158.0.8127.108. The earlier 0.23.0 pin was superseded by the paired update recorded below.
- The 0.24.0 release notes describe additive APIs for profile-trusted X.509 certificates and isolated-world JavaScript evaluation, plus an initialization-time Guava version diagnostic and a Gradle-plugin guard against resolving Guava below 31. The published notes do not identify a breaking change to the APIs Caspian currently uses; source/build compatibility has not been verified.
- Cefrium's release policy states that security fixes are delivered in newer engine releases and are not backported to older releases. Therefore the paired 0.24.0 update is now implemented. The exact resolved dependency graph, plugin enforcement, artifact resolution, adapter compilation and package-size impact remain unverified and belong to Stage 8.
- Cefrium's release page says each release includes a version-specific SPDX SBOM, NOTICE, and signed SHA-256 sums. The exact 0.24.0 artifacts have not yet been independently retrieved or inspected here; they remain the distribution blocker for the currently pinned app.
- Official source: https://cefrium.com/releases/ (checked 2026-12-25). No build or test was run.


### Profile deletion policy and source fix — 2026-12-25

- Approved policy: a profile cannot be deleted while it has any unfinished regular download, including paused or interrupted items. Completed and canceled downloads are terminal and do not block deletion. Torrent records remain app-wide and are not part of this profile policy.
- `BrowserDownloadCoordinator.hasUnfinishedDownloads(profileId)` now treats every state except `COMPLETE` and `CANCELED` as unfinished. This is intentionally conservative: an unknown/non-terminal engine state also blocks deletion rather than risking loss of resumable work.
- `SettingsActivity.deleteProfile()` uses the new guard and, after the Cefrium profile and profile registry are successfully removed, immediately calls `BrowserDownloadCoordinator.removeProfile()`.
- `removeProfile()` closes the profile's observer subscription, removes its in-memory download records, and clears the remembered display-name metadata associated with those records. Existing published download files are not deleted.
- Source changed on `main`: `BrowserDownloadCoordinator.kt` and `SettingsActivity.kt`. No build or tests were run, in accordance with the Stage 8 verification boundary. Runtime behavior and callback-race handling remain to be verified at Stage 8.


### Browser-session permission cancellation fix — 2026-12-25

- Approved targeted fix: adapter-driven cancellation during session detach, renderer termination, and close now notifies `BrowserSessionListener.onPermissionRequestCanceled(requestId)` before denying the underlying Cefrium request.
- The adapter removes each request from its identity map before notifying the listener and denying it. This makes a later Cefrium cancellation callback harmless: it cannot emit a duplicate notification for the same request.
- This invalidates `MainActivity`'s matching pending Android runtime-permission flow, setting its canceled flag before a later OS result can grant the stale website request or persist an ALLOW decision.
- Explicit Cefrium-originated cancellation continues through the existing callback path. User-driven grant/deny behavior is unchanged.
- Source changed on `main`: `engine/cefrium/CefriumBrowserSession.kt`. No build or tests were run, in accordance with the Stage 8 verification boundary. Runtime callback ordering and teardown behavior remain to be verified at Stage 8.

### Stage 0 closure checkpoint — 2026-12-25

This checkpoint supersedes earlier open findings where a later implementation entry in this document records a fix.

**Source-audit disposition**
- The current source review has covered the Android shell and Settings responsibilities, engine adapter/session lifecycle, profile stores/deletion, website permission callbacks, regular-download coordination and publishing, torrent persistence/background execution, filter-list ownership, split/private session limits, Rust workspace/JNI/HTTP transport, dependency declarations, and native-build task configuration.
- The profile-deletion guard and adapter-driven website-permission cancellation findings recorded above have targeted source fixes on `main`. Their runtime behavior remains unverified and belongs to Stage 8.
- Cefrium plugin and SDK are now paired at 0.24.0. The 0.23.0 compatibility audit below is retained as historical evidence for the prior pin; current compilation remains unverified until Stage 8.
- The Cefrium attribution and redistribution summary has now been added to `docs/THIRD_PARTY_NOTICES.md`. The exact 0.24.0 NOTICE and SPDX SBOM are not independently retrieved or inspected. The official guide identifies the versioned filenames and confirms they are covered by the signed release checksum. The exact NOTICE remains mandatory for distribution; this summary does not replace it.
- The attempted direct retrieval of the Codeberg release assets was inaccessible through the current retrieval path. No artifact contents or checksum/signature verification are claimed.

**Remaining Stage 0 exit items**
1. Obtain and inspect the exact Cefrium 0.24.0 NOTICE and SPDX SBOM; verify the detached signature and SHA-256 manifest against the published signing fingerprint.
2. Complete reproducible dependency/license inventory after resolving the actual Gradle and Cargo dependency graphs. Cargo.lock and the Gradle wrapper are now committed; Gradle dependency lockfiles and dependency-verification metadata remain absent.
3. Finish build-environment/CI reproducibility, including explicit cargo-ndk 3.5.4 installation/enforcement. The wrapper is committed but its invocation remains unverified until Stage 8.
4. Confirm no additional uncovered source ownership/lifecycle issue remains. Do not repeat already completed audits without new evidence.

**Boundary and stopping rule**
- Source-level findings that can be established without compiling or running the app are to be closed in this pass.
- Build resolution, transitive dependency enumeration, native ABI packaging, wrapper execution, runtime lifecycle, security, and performance verification are Stage 8 work and must not be pulled forward.
- Stage 0 is not declared complete until the exact release notice/SBOM and remaining documentation/reproducibility items above are resolved or explicitly recorded as release blockers. No build or test was run for this checkpoint.

### Stage 1 shell and session lifecycle checkpoint — 2026-12-25

**Scope:** Source-only review of `CaspianApplication.kt`, `MainActivity.kt`, `BrowserSessionManager.kt`, `TabWorkspace.kt`, and the existing engine-neutral/Cefrium session boundary. No builds or tests.

**Confirmed in current source**- The Application owns the process-retained tab workspace, browser-session manager, download coordinator, and lazy torrent subsystem. Native compatibility initialization is asynchronous; the Rust HTTP runtime remains lazy and process-scoped.
- Activity recreation detaches browser sessions and listener delegates; session adapters use weak Activity references and rebind surfaces to the new Activity. Finishing the task closes sessions and clears ephemeral private state.
- The session manager enforces a two-instance budget, reduces page capacity while the private-context keeper exists, and restricts split view to two normal tabs. Split activation closes unrequested cached sessions rather than exceeding the budget.
- The tab workspace persists normal tabs and the last normal selection, keeps private tabs in memory only, and rejects/clears split selection when private tabs are present.
- Renderer termination is surfaced through the per-tab listener proxy and the existing explicit recovery UI. Website permission cancellation during adapter teardown now invalidates the Activity-side pending OS permission request through the separately documented fix.
- No additional source-level ownership defect was established in this bounded pass. The existing single-module/native-Views design and two-session budget remain unchanged.

**Disposition**
- Stage 1 shell/session source audit: complete for the inspected ownership and lifecycle paths.
- Activity recreation, renderer recovery, private keeper, split-view memory budget, and permission callback ordering remain runtime-verification items for Stage 8.
- No speculative shutdown API or broad Activity refactor is justified by this inspection. The process-scoped Rust runtime is intentionally not shut down during Activity destruction.
- Continue to the next implementation stage without repeating this audit unless new source evidence or a runtime result identifies a defect.

### Stage 2 Cefrium adapter source checkpoint — 2026-12-25

**Scope:** Current `CefriumBrowserEngine.kt`, `CefriumBrowserSession.kt`, and the app-owned `BrowserEngine`, `BrowserSession`, and `BrowserSessionListener` contracts. Compared the adapter's public API usage with the pinned 0.23.0 release/API documentation.

**Confirmed**
- Cefrium-specific browser, profile, cookie, download, and permission types remain inside the adapter package. The rest of the app uses the app-owned engine/session contracts.
- Normal sessions resolve a named Cefrium profile; private sessions use Cefrium's incognito profile and private browser creation path. Profile-scoped filtering exceptions and enablement are applied when the session is created.
- Browser surface attachment, Activity rebinding, navigation, renderer termination, permission requests/cancellation, download intent handoff, media-session enablement, and close/detach are all routed through the adapter.
- The adapter's use of `moveToActivity(activity)` is supported by the pinned 0.23.0 release: it is explicitly listed among 0.23.0 additions. It is not an accidental dependency on 0.24.0.
- Download observation and retrieval map Cefrium states to app-owned states, preserving interrupted/unknown status conservatively. Site-data and cookie APIs expose metadata only; cookie values are not returned to the UI contract.
- No additional source-level adapter defect was established in this bounded review. The existing boundary is retained; no adapter rewrite or engine migration is justified.

**Disposition**
- Stage 2 adapter source audit: complete for the inspected engine/session/API boundary.
- Artifact resolution, compilation, callback ordering, renderer lifecycle, private-profile isolation, cookie/site-data behavior, and downloads remain Stage 8 verification.
- Cefrium 0.24.0 is the current upstream release as of 2026-12-26 and the app's paired SDK/plugin pin. The 0.23.0 API review below records the adapter's prior baseline.
- No builds or tests were run.

**Historical adapter reference:** Cefrium 0.23.0 release notes (including `moveToActivity`): https://www.cefrium.com/releases/ ; API reference: https://www.cefrium.com/docs/com/cefrium/Cefrium.html

### Stage 3 browsing-data privacy finding — 2026-12-25

**Scope:** Address/search resolution, profile-scoped bookmark/history storage, and the browser menu actions that read or clear saved pages.

- `BrowserDataStore` correctly stores bookmarks and history under an explicit profile ID, excludes private visits from history, and deletes profile rows transactionally.
- Bookmark creation is disabled in private tabs.
- **Privacy defect found:** Private tabs have `profileId == null`, but the browser menu resolves that to the literal `"default"` when opening Bookmarks, History, and Clear history. As a result, a private session can display the Default profile's persistent bookmarks/history, and Clear history from a private tab can delete the Default profile's history. This crosses the normal/private boundary and is not consistent with the existing private-browsing policy.
- No source change applied yet. The narrow recommended correction is to hide or disable the persistent Bookmarks, History, and Clear history menu actions while the selected tab is private. Normal-tab behavior remains unchanged. Do not add a private history store.
- Address/search resolution and normal-profile history recording were inspected; no additional defect was established in this bounded pass.


### Stage 3 private browsing-data menu fix — 2026-12-25

- Approved and applied the targeted correction in `MainActivity.showBrowserMenu()`: persistent Bookmarks, History, and Clear history menu actions are now added only when the selected tab is not private.
- The existing Bookmark page creation entry remains disabled in private tabs. Normal-profile menu behavior and `BrowserDataStore` storage semantics are unchanged; no private history store was introduced.
- This removes the private-tab path that could read the Default profile's saved pages or clear its history through the `profileId ?: "default"` fallback.
- Source changed on `main`: `app/src/main/java/com/revivelabs/caspianbrowser/MainActivity.kt`. No build or tests were run, in accordance with the Stage 8 verification boundary. Menu visibility and normal/private behavior remain to be verified at Stage 8.


### Stage 3 core browsing source checkpoint — 2026-12-25

**Scope:** Current address/search resolution, navigation callbacks and controls, profile-scoped bookmark/history storage, normal/private menu separation, normal-tab persistence/restoration, renderer recovery state, and the main browser/tab-overview XML layouts.

**Confirmed**
- Address input trims empty input, routes magnet links separately, accepts explicit HTTP(S), recognizes domain-like hosts, and otherwise builds a search URL from the selected profile's configured provider. Search query encoding is delegated to Android's URI encoder.
- Back/forward/reload/stop controls are bound to the active engine session; navigation state and loading callbacks update the shell. Successful final navigations are recorded to the matching profile's history, while private visits are excluded.
- Bookmark/history rows are explicitly profile-keyed; history is bounded to 500 rows per profile. Profile deletion removes that profile's rows transactionally.
- Normal tab metadata, selected normal tab, last URL/title, and manual recovery marker are persisted. Private tabs are excluded from persistence, and the last normal selection is retained while a private tab is selected. Malformed/duplicate tab IDs are skipped; split references are validated against restored normal tabs.
- The private browsing-data menu fix is present in current MainActivity.kt: persistent Bookmarks, History, and Clear history entries are only created for normal tabs. Bookmark creation remains disabled for private tabs.
- Page networking, cookies, and browser cache remain owned by Cefrium/Chromium; the Rust HTTP transport is not used for ordinary page requests.

**Accessibility follow-up**
- The main browser layout gives the profile control a 38dp view and the address-bar reload/privacy controls 34dp/36dp views. These are below Android's commonly recommended 48dp minimum touch target. Bottom-toolbar controls are 48dp. No layout change was made during this audit; preserve the visual icon sizes while expanding the affected hit areas.

**Disposition**
- Stage 3 core browsing source audit: complete for the scoped navigation, data, tab-persistence, and recovery paths.
- Runtime navigation, process restoration, history/bookmark behavior, and accessibility interaction remain Stage 8 verification items. The undersized top-bar hit areas remain a small source-level accessibility refinement before Stage 3 visual polish can be considered complete.
- No build or tests were run.


### Stage 3 top-bar touch-target correction — 2026-12-25

- Expanded the profile, reload, and privacy controls in `activity_main.xml` to 48dp square hit areas.
- Adjusted only their internal padding to preserve the previous icon artwork dimensions; the toolbar row and address-bar height remain unchanged.
- Source commit: `0b7dc797295658ffc9fc5bd0029e92f842a73739`.
- No build or interaction test was run; visual fit, touch response, and narrow-screen layout remain Stage 8 verification items.


### Stage 4 profile isolation source checkpoint — 2026-12-25

**Scope:** Kotlin profile registry and preferences, tab ownership/restoration, Cefrium profile resolution/deletion, site permissions and saved data, download ownership/deletion guards, and the current Rust core/network/JNI profile-operation boundary.

**Confirmed**
- Kotlin profile IDs are generated as `profile_` plus UUID hex, validated to the same 1–64 ASCII alphanumeric/underscore/hyphen format as Rust `ProfileId`; both reject the literal `null`.
- New normal tabs capture the selected profile ID. Existing tabs retain their ID after profile selection changes. Private tabs store no profile ID, are not persisted, and use Cefrium's incognito profile.
- Cefrium normal sessions resolve explicit named profiles; private sessions resolve incognito. Site-data and cookie management use the explicitly supplied normal profile ID.
- Search, appearance, toolbar, ad/tracker settings, bookmarks/history, and normal permission decisions are profile-scoped. Private permission decisions use an in-memory map and are cleared with the private context.
- Profile deletion is blocked for normal tabs referencing the profile and delegates browser data deletion to Cefrium. Caspian-owned preferences, permission rows, history/bookmarks, and download metadata are removed after the engine deletion call returns without throwing. Deferred Cefrium deletion is surfaced to the user.
- Rust `ProfileId` is an opaque validated value. `OperationRequest` carries explicit profile and operation IDs plus a cancellation token; the JNI bridge validates both IDs and indexes active/cancelable work by the pair. No mutable global active-profile value or Rust profile storage/cache exists.
- The Kotlin native bridge currently has no product-flow call site for `openHttp` or `cancelHttp`; the Rust HTTP transport is a foundation, not an integrated download executor. Therefore there is no current Rust profile-owned transfer/cache state for profile deletion to clear.

**Defect — download-state readiness race**
- `BrowserDownloadCoordinator` starts asynchronous Cefrium download enumeration during initialization/refresh, but `hasUnfinishedDownloads(profileId)` checks only the in-memory `records` map and has no per-profile initial-snapshot readiness state.
- Settings can attempt profile deletion before the asynchronous initial enumeration callback has populated records. An existing paused/interrupted/unknown transfer could therefore be missed by the deletion guard.
- Corrected on 2026-12-25: coordinator now tracks loaded/loading download snapshots per profile. Unknown state triggers an asynchronous snapshot request and blocks deletion until its callback completes; refresh invalidates readiness while rebuilding records; profile removal clears readiness state. Existing non-terminal-state policy is unchanged. Source commits: `b8f9a66`, `8918c5d`.

**Rust integration gate**- Before Stage 6 connects Rust HTTP execution to Cefrium download requests, add a profile-scoped cancellation/drain path so deletion can stop or reject new native operations and settle all active operations for that profile before deleting profile-owned data. Do not add no-op APIs while Rust has no profile-owned persistent resources.
- Keep the existing direct JNI bridge and explicit profile/operation identity. Do not route ordinary page requests through Rust.

**Disposition**
- Stage 4 source audit: partial. Profile identity propagation and current ownership boundaries are understood; the download readiness race has a targeted source correction.
- Rust profile-aware HTTP contract reviewed; actual download integration remains Stage 6 work.
- No build or tests were run.

### Stage 5 privacy and content-control source checkpoint — 2026-12-25

**Scope:** Current profile-scoped website permission decisions and Android runtime prerequisites; EasyList/EasyPrivacy initialization and profile-specific protection state; private-session permission/protection lifecycle; normal-profile site-data and cookie management; private-session clearing and private download staging; Android network/backup policy; and the current Rust HTTP/JNI boundary. Kotlin and Rust source were both included. No builds or tests.

**Confirmed in current source**
- BrowserPermissionStore persists normal decisions by profile, exact origin, and permission type. Private decisions use a separate in-memory map; the private path does not read or write the persistent Default-profile key space.
- Website permission requests fail closed for empty/blocked requests. Saved ALLOW decisions are applied only after the Android runtime permission prerequisites are present. When Android permissions are missing, persistent ALLOW is saved only after the OS result confirms the prerequisites.
- The existing adapter cancellation path notifies the Activity before denying detached/terminated/closed requests. The Activity marks a pending OS permission request canceled, and its eventual result is ignored.
- EasyList and EasyPrivacy are initialized from CaspianApplication; normal-profile enablement and exceptions are stored under profile-specific preference keys. Private browsing forces protection on and uses PrivateContentProtectionState, an in-memory exception set.
- The final private-tab close synchronizes and closes the incognito keeper, clears private permission decisions, clears private content-protection exceptions, and deactivates private download observation. Task finish and explicit Clear private session also clear private state. Explicit clearing closes private page sessions, cancels pending private download consent, clears ephemeral permission/protection state, and discards unpublished private staging through the download coordinator. Startup cleanup removes leftover private staging.
- Site-data inventory, site-data deletion, cookie inspection, and cookie deletion are exposed only for an explicitly selected normal profile. Cookie UI receives name/domain/path/expiry/Secure/HttpOnly/SameSite metadata; cookie values are not mapped into the app-owned model or displayed. Private site data remains outside the persistent Settings inventory; whole-session clearing is the supported private cleanup path.
- Android manifest sets allowBackup=false and usesCleartextTraffic=false. Browser page requests, cookies, and browser cache remain within Cefrium/Chromium; no custom app-level DNS or Tor path was introduced.
- Rust HTTP transport remains without a Kotlin product-flow caller. It accepts only HTTP(S), rejects URL credentials and general Authorization/Proxy-Authorization request headers, and accepts a separate optional Cookie value for one request. Automatic redirects are disabled; the response exposes only allowlisted Location/range/validator/content metadata and never exposes Set-Cookie or authentication-challenge headers. It owns no cookie jar, credential store, or disk cache. It is not a substitute for browser page networking.

**Disposition**
- No new source-level privacy defect was established in the inspected Stage 5 paths; no code change was justified.
- Profile isolation, private-session cleanup, website permission prerequisites/cancellation, metadata-only cookie handling, and current Kotlin/Rust network boundaries are source-audited.
- Rust transfer integration must retain the existing Stage 4/6 gate: before native transfers become product flows, design profile-scoped operation cancellation/drain and settle active work before deleting profile-owned data. Do not add unused APIs now.
- Runtime behavior, filter-list effectiveness/update failures, actual Chromium/Cefrium storage isolation, DNS/cache behavior, cookie API semantics, and Android permission callback ordering remain Stage 8 verification items. The source audit does not claim network anonymity or per-profile DNS isolation.
- No build or test was run.

### Stage 5 follow-up — private-origin torrent persistence policy resolved — 2026-12-26

The user selected strict private mode: private tabs cannot create app-wide persistent torrents. Existing normal-tab torrents remain app-wide and continue when private tabs open or close.

Implementation on main:
- Hide Add torrent file from the private-tab menu.
- Reject magnet submissions and torrent-file imports from private tabs at shared entry points, including external intents and delayed picker callbacks.
- Show an explanation when private-tab torrent creation is rejected.
- Source commits: `614f6b25433d704be4866a93ff15664709e9d05a`, `e455eb443c880c0ce4fe10c169fc60ce4d6ee850`.
- Source-only verification recorded in the Stage 6 follow-up below; runtime verification remains Stage 8.

### Stage 6 existing download and torrent pipeline source checkpoint — updated 2026-12-26

**Scope:** Cefrium regular-download handoff; Kotlin download coordination, private/normal staging, destination persistence and MediaStore/SAF publishing; libtorrent4j engine/store and Android background scheduling; Rust HTTP/JNI contracts, cookie boundary and redirect helper; current media/playlist ownership. No builds or tests.

**Regular downloads confirmed**
- Cefrium remains the actual HTTP/HTTPS browser-download executor. Kotlin owns consent, profile/private identity, staging, destination selection, records and publishing.
- The engine-neutral `BrowserDownloadRequest` now carries the originating normal-profile ID and a URL-scoped cookie provider bound to the exact Cefrium profile. Private requests carry no persistent profile ID and use the exact session's in-memory incognito profile. The provider rejects non-HTTP(S) URLs and suppresses results after session closure.
- Rust JNI now accepts an optional Cookie value separately from ordinary headers. Rust redacts the value from request Debug output, disables automatic redirects, and exposes only allowlisted Location, range, validator and content metadata. It owns no cookie jar or credential store.
- `NativeHttpRequestExecutor` resolves at most ten redirects on a worker thread, validates credential-free HTTP(S) targets, closes intermediate responses, and obtains a fresh cookie header for every destination URL. This helper is now called by the coordinator-connected native runner; cancellation suppresses late cookie callbacks.
- The native HTTP path now has validated single-range and optional If-Range request plumbing, a source-implemented single-stream worker, and a standalone validator-backed segmented worker with bounded concurrency, exact range/validator checks and positional assembly. Both workers are connected to the coordinator/UI for eligible GET requests. Normal single-stream checkpoints and profile/private operation drains are source-integrated; terminal-record history, segmented completed-range checkpoints and broader retry policy remain pending. Cefrium remains the fallback executor.
- Normal destination URI and display-name metadata are persisted by staging path. Private destination state is held only in memory; private staging names are prefixed and cleaned on startup. Ending private context closes private observation, discards unpublished private staging, and clears private destination/path maps.
- MediaStore publishing uses pending entries and removes the entry on copy/publish failure. SAF publishing writes to the newly created CreateDocument URI; failure now attempts truncation using `wt` mode and retains the staging source for retry. It does not delete the selected document. Verify provider-specific behavior in Stage 8.
- Pause/resume remains delegated to Cefrium. No source evidence establishes robust process-death resume guarantees for regular browser downloads; retain Stage 8 verification.

**Torrent pipeline confirmed**
- One process-owned TorrentEngine owns one libtorrent4j SessionManager. Mutations are serialized on its single worker; completed-file publishing uses a separate single-thread executor. TorrentStore persists app-wide records, source/magnet data, copied torrent metadata, resume paths, progress/state and destination tree; native handles are recreated, not persisted.
- Magnet and .torrent entry points create persistent app-wide records. The engine currently uses libtorrent defaults and exposes no user-facing peer/connection concurrency control or shared Download Acceleration preference.
- Resume-data saves are requested on explicit pause/interruption and lifecycle/background paths, with a 15-second debounce for repeated snapshots. Android 14+ uses a user-initiated transfer job; fallback/older versions use a data-sync foreground service.
- Torrent records and settings remain app-wide. Strict private-tab torrent rejection is implemented; existing normal-tab torrents remain unaffected by private-tab lifecycle.

**Download acceleration decision**
- The user approved Off, Balanced and Fast, with Balanced as the default. HTTP segment concurrency and torrent session connection concurrency must be tuned independently.
- The pinned libtorrent4j 2.1.0-39 API exposes session-wide connection-limit controls; no per-torrent connection-limit setter was found. Preserve libtorrent defaults for Off and use bounded limits for Balanced/Fast.

**Disposition and implementation gates**
- The profile-bound cookie provider, optional JNI Cookie argument, validated single-range/If-Range request parameters, Rust no-auto-redirect behavior, response metadata allowlist, Kotlin redirect resolver, single-stream worker and standalone segmented worker are source-implemented.
- Next integration work must add safe Range/validator handling, native transfer state and persistence, cancellation/pause/resume/retry semantics, profile-scoped stop/reject-new-work and drain, and coordinator/UI integration before Cefrium execution can be replaced.
- Keep Kotlin ownership of Android destinations, staging, publishing, records and lifecycle. Rust owns only explicitly routed HTTP transfer work; torrent piece scheduling stays in libtorrent4j.
- No build or test was run; Stage 8 restriction remains in force.


### Stage 6 private torrent entry-point restriction — 2026-12-25

The user selected policy A: torrents cannot be created from private tabs. Normal-tab torrent transfers remain app-wide and persistent; existing transfers are not stopped when a private tab opens or closes.

Implementation on main:
- Hide the Add torrent file tab-menu item while the selected tab is private.
- Guard both magnet creation and .torrent file import at their shared entry methods. This covers the address bar, external VIEW/SHARE intents, and file-picker results that return after the user changes tabs.
- Show a concise explanation when a private-tab entry is rejected.
- No changes to torrent storage, transfer execution, existing app-wide transfers, or normal-tab ingestion.
- Source commit: 614f6b25433d704be4866a93ff15664709e9d05a. String commit: e455eb443c880c0ce4fe10c169fc60ce4d6ee850.
- Source-only verification required; no build/test before Stage 8.


### Stage 6 shared Download Acceleration — integration checkpoint — 2026-12-25

The user approved the shared three-level setting: **Off**, **Balanced**, and **Fast**, with **Balanced** as the default. This confirms product behavior only; it does not authorize unsafe transfer-path replacement.

Source findings:
- `BrowserDownloadRequest` currently carries URL, suggested filename, MIME type, tab ID and private-mode identity, but no originating request headers.
- `NativeCoreBridge.nativeHttpOpen` currently accepts profile ID, operation ID, URL and GET/HEAD method only. Rust `HttpRequestInput` supports headers internally, but the JNI bridge does not expose them.
- Rust transport deliberately rejects Cookie and Authorization request headers and has no cookie/auth store. It is not yet a regular-download executor.
- Cefrium remains responsible for regular transfer execution. Replacing it with Rust without a request-scoped authentication bridge risks breaking authenticated downloads or saving login/error responses.
- The pinned libtorrent4j 2.1.0-39 source exposes session-wide `SessionManager.maxConnections(int)` and `SettingsPack.connectionsLimit(int)`. The inspected `TorrentHandle` API does not expose a per-torrent connection-limit setter. `maxPeers` / `maxPeerlistSize` controls the known-peer list, not live connection concurrency.
- Therefore torrent acceleration should tune the session-wide connection limit; do not mislabel peer-list size as active peer concurrency. Preserve libtorrent's default when Off. Numeric Balanced/Fast caps remain to be chosen conservatively.
- Regular HTTP segmentation must use bounded Range requests, known length and validators, verify every response range, assemble safely, and fall back to Cefrium/single-stream when the server or authentication context cannot be handled.
- The request-scoped, in-memory, profile-bound cookie bridge is approved and its adapter/JNI/redirect groundwork is implemented. Remaining work is coordinator integration, operation cancellation/drain before profile deletion, and ensuring private credentials are discarded on every terminal path.

Decision record: `docs/DECISIONS/0025-shared-download-acceleration.md`.
Source changes now implement the profile-bound cookie provider, JNI Cookie argument, manual redirect helper, single-stream worker and standalone segmented worker. The preference, Settings UI, coordinator/UI integration, native transfer lifecycle and torrent connection tuning remain unimplemented. No build or test was run; Stage 8 restriction remains in force.


### Stage 6 — Native HTTP pause/resume policy approval — 2026-12-26

The user approved validator-safe pause/resume behavior:
- Retain partial data only when byte-range support and a strong ETag or Last-Modified validator are available.
- Resume with Range and If-Range; verify 206, exact Content-Range, total length, stable final URL, identity encoding and unchanged validator.
- If support or consistency is uncertain, discard partial data and restart from byte zero. Never append unverified bytes.
- Pause is distinct from cancellation. Explicit cancel and private-context teardown discard partial data.
- Normal checkpoints must be atomic, profile-scoped and credential-free. Private checkpoints are memory-only and discarded with the private context.

This is an approved policy, not an implemented feature. Current native workers still delete temporary files on cancellation. Coordinator integration, durable checkpointing, cancellation/drain, profile deletion coordination and UI state transitions remain pending. Cefrium remains the active regular-download executor. No builds or tests were run.


## Stage 6 — Native HTTP checkpoint-store foundation (2026-12-26)

- Added `NativeHttpCheckpointStore` and metadata types in the nativecore package.
- Normal-profile checkpoint files use Android `AtomicFile`; private checkpoints are held only in an in-memory map and cleared through an explicit private-context method. No private checkpoint is written to disk.
- Checkpoints are keyed by profile and operation identity and validate credential-free HTTP(S) source/final URLs, strong ETag or Last-Modified validators, identity content encoding, total length, transfer mode, staging path/identity, and ordered non-overlapping completed byte ranges.
- The persisted model contains no cookie header, Authorization value, or other authentication field. The store exposes normal-checkpoint enumeration and profile-scoped removal for later recovery/deletion integration.
- This is storage groundwork only. Workers do not yet pause at durable boundaries or restore from these records; the coordinator, UI, native operation drain and profile deletion path are not integrated. Cefrium remains the active regular-download executor.
- Source-only change; no build or test was run, consistent with the Stage 8 gate.


## Stage 6 — Single-stream pause/resume source implementation (2026-12-26)

- Added distinct transfer control states: running, pause requested, and canceled. Pause interrupts active native HTTP operations without setting the canceled state; explicit cancel remains destructive.
- The single-stream worker uses a stable staging-side `.part` file, syncs written bytes before checkpointing, and retains them only when the original response provides known length, `Accept-Ranges: bytes`, identity encoding, and a strong ETag or Last-Modified validator.
- Normal checkpoints use the AtomicFile store; private checkpoints remain in memory. Checkpoint metadata is profile/operation scoped and excludes cookie/authentication values.
- Resume uses Range plus If-Range. The worker verifies HTTP 206, exact Content-Range start/end/total, stable final URL, identity encoding, matching validator and actual final byte count. A missing/mismatched checkpoint or response causes partial data to be discarded and a fresh transfer from byte zero.
- Segmented workers now propagate pause separately from cancellation, cancel and join the current batch, and discard the incomplete temporary file. They do not yet checkpoint completed segments, so segmented resume restarts from zero.
- The strategy runner passes the checkpoint store to the single-stream worker and reports paused/checkpoint state. The runner and workers remain disconnected from BrowserDownloadCoordinator and UI; Cefrium remains the active regular-download path.
- Source-only review; no build or test was run, consistent with the Stage 8 gate.


## Stage 6 — Native download control source correction (2026-12-26)

- Source inspection found that `NativeHttpDownloadControl` used `AtomicReference` without importing it in `NativeHttpDownloadWorker.kt`.
- Added the missing `java.util.concurrent.atomic.AtomicReference` import in commit `b4aac78122e2ff3eac9fc2cc4f6d2b026cb13fb0`.
- This is a source-level correction only. It does not establish compilation; Stage 8 remains the first build/test stage.
- Native execution remains disconnected from `BrowserDownloadCoordinator`. The integration must preserve the pending Cefrium callback until a bounded native preflight establishes that native takeover is safe; authentication challenges and unsupported cases must remain on Cefrium. Operation draining, profile deletion, private teardown and UI action routing remain required before native takeover.


## Stage 6 — Download request method boundary (2026-12-26)

- The pinned Cefrium 0.23.0 release explicitly adds `CefriumBrowser.DownloadItem.getMethod()`, returning GET or POST (official release notes: https://www.cefrium.com/releases/, 0.23.0 Added section).
- Added the originating method to the engine-neutral `BrowserDownloadRequest` and populated it from Cefrium's download item.
- Native HTTP takeover must be restricted to GET. POST/form downloads remain on Cefrium because the current native request contract has no POST body or replayable request payload. Do not infer GET from the URL or MIME type.
- This is an integration prerequisite only; the coordinator still uses Cefrium for all transfers. No build or test was run.


## Stage 6 — Bounded native HTTP transfer manager foundation (2026-12-26)

- Added process-owned `NativeHttpDownloadManager`, lazily owned by `CaspianApplication`.
- The manager separates transfer execution (2 workers, queue capacity 8) from segmented request execution (6 workers, queue capacity 24). Both use bounded queues and reject overload rather than accumulating unbounded work.
- It constructs the existing strategy runner and checkpoint store, and exposes operation-scoped start, pause/cancel control, and private-context checkpoint clearing. The manager itself does not own destination consent, UI records, publication, or browser profile policy.
- This is execution infrastructure only. `BrowserDownloadCoordinator` does not yet invoke it; no native download is active in the app. Private cancellation still needs coordinator-level drain/teardown ordering before the feature can be enabled. No build or test was run.



## Stage 6 — Native transfer admission and teardown gate (2026-12-26)

- Updated `NativeHttpDownloadManager` so transfer admission and teardown share one synchronization boundary. A start racing with profile/private teardown is either admitted before the gate closes and becomes visible to the drain, or rejected after closure.
- Added profile-scoped `blockProfileAndDrain(profileId)` and `unblockProfile(profileId)`. A timed-out drain leaves that profile blocked; unblocking is only appropriate when profile deletion is abandoned and the profile remains valid.
- Private-context deactivation closes admission before canceling and waiting for existing operations. The private checkpoint store is cleared only after a successful drain; a timeout leaves the context closed and does not clear checkpoint data while an operation may still be using it.
- Source commit: `5c6a5adb66e35a4db07ed907b8ca92f736e7cc68`.
- This does not yet connect the manager to `BrowserDownloadCoordinator`, profile deletion UI, or download actions. Cefrium remains the active regular-download executor. No build or test was run.

## Stage 6 — Native HTTP coordinator integration (2026-12-26, source-only)

- Connected the native HTTP manager and acceleration-aware runner to BrowserDownloadCoordinator and the existing Downloads UI. Eligible HTTP(S) GET requests use the native path after destination consent; non-GET requests stay on Cefrium.
- Kept the original Cefrium BeforeDownloadCallback pending while native work runs. On native success the callback is canceled; on native failure the same staging path is handed to Cefrium. The handoff is guarded in profile deletion checks so a pending Cefrium fallback cannot be mistaken for an idle profile.
- Added native records to the existing BrowserDownloadRecord list/action flow. Progress is marshaled to the main thread; pause/resume/cancel/remove route through the coordinator. Normal single-stream checkpoints are restored after process restart; private transfer state remains memory-only.
- Added an engine-neutral profile cookie-provider capability. Cefrium cookie lookup is requested on the UI thread from the exact originating profile; redirect hops retrieve fresh URL-scoped cookies. Cancellation invalidates late cookie callbacks.
- Native failures, unsupported Range behavior and unexpected HTML responses fall back to Cefrium while the original callback remains available. Native POST/form downloads are not taken over.
- Profile deletion closes native admission and drains before profile data removal. Private teardown closes native admission, drains, discards private partial state, and closes the incognito keeper only after a successful drain. A timeout leaves the private context closed and the keeper retained for a later retry.
- The native runner resumes a saved single-stream checkpoint using its original validator/range protocol even if the user changes the acceleration setting while paused. Segmented pause still discards in-flight data and resumes from zero.
- Startup removes uncheckpointed native partial files and recovers completed staging files that were atomically renamed just before process death but not yet published. The old unused standalone transfer primitive was removed in favor of the bounded manager.
- Restored checkpoints are discarded if their owning profile no longer exists. Profile cleanup preserves display-name metadata for staged files awaiting publication. Native-owned staging paths suppress any late Cefrium cancellation callback so it cannot delete a completed native file. Checkpoints also retain the originating MIME type so resumed HTML downloads are not misclassified as authentication pages.
- Remaining source gaps: a restored native transfer that encounters an auth-only response cannot hand back to a prior Cefrium callback and is marked interrupted. SAF truncation behavior is provider-dependent and remains a Stage 8 verification item. These do not change the Stage 8 no-build/no-test rule.
- Relevant implementation commits include 256245ba, 9627c5c6, af7cadbd, 303de804, b3383fcf, 5a7d6895, fba43fd5, eeaeda1c, 2fbdba6c, 28d4a798, and subsequent targeted lifecycle/fallback fixes. Current main source must be fetched before further edits.
- No builds or tests were run.


## Stage 6 — Durable native download history (2026-12-26, source-only)

- Added an AtomicFile-backed per-record metadata store for normal-profile native download records. It stores operation/profile identity, source URL, staging path, MIME type, byte counts, state, timestamps and display name; cookie headers and other authentication material are excluded.
- The coordinator persists only record creation and durable state changes (including pause/resume and terminal transitions). Progress callbacks update the in-memory record but do not trigger repeated disk writes.
- History is restored into the existing Downloads list. Non-terminal entries are normalized to Interrupted after process death; a matching valid checkpoint restores resumability. Completed entries whose staged file remains are retried through the existing publisher recovery path. If a complete native staging file exists after process death while the last saved state was still In Progress, restore promotes the record to Complete and retries publication; interrupted entries without a checkpoint remain resumable from byte zero.
- Removing a native record or deleting its profile removes the corresponding history metadata. Private records are rejected by the store and remain process-memory-only.
- Source-only implementation; no build or test was run. Stage 8 must verify process-death recovery, storage behavior and list actions.


## Stage 6 — Durable segmented HTTP checkpoints (2026-12-26, source-only)

- Replaced the random temporary file with the coordinator's stable staging-side `.part` path so startup recovery can identify the exact partial file.
- A segmented checkpoint stores the source/final URL, profile/operation identity, exact staging path and total length, MIME type, identity encoding, strong ETag or Last-Modified validator, original segment size and completed ranges. No cookies or authentication values are stored.
- The worker persists an empty checkpoint before segment execution, then after each bounded batch forces the file bytes before atomically adding the exact completed ranges. A batch interrupted by pause is not checkpointed; any incomplete or uncheckpointed segment is safely re-requested.
- Resume validates the source URL, staging path and total file length, original segment size, and every completed range's exact segment boundaries. It uses the saved final URL and If-Range validator for remaining segments and verifies 206, exact Content-Range, total, final URL, identity encoding, validator and actual byte count.- The runner preserves the saved transfer mode and segment size even if the global acceleration preference changes while paused. Invalid/unsafe range state deletes the partial and falls back to a fresh single-stream transfer. Explicit cancel deletes both checkpoint and partial file; private checkpoints remain memory-only.
- Coordinator recovery now counts the sum of completed ranges rather than assuming they are contiguous.
- Source-only implementation; no build or test was run. Stage 8 must verify concurrent pause/cancel races, process death around file sync and AtomicFile writes, validator changes, disk-full behavior, and performance overhead.


## Stage 6 — SAF partial-write handling (2026-12-26, source-only)

- The selected SAF URI originates from ActivityResultContracts.CreateDocument; it represents a newly created document. Publication now opens it with `wt` truncating mode so retries replace rather than append.
- If copying staged bytes fails, the publisher attempts to reopen the same URI with `wt` and close it to clear partial bytes. It deliberately does not delete the URI. The complete app-owned staging file and remembered destination remain intact for retry.
- `forgetDestination()` continues to remove only the destination URI key. The separate display-name key is intentionally retained because completed Cefrium records still use it after the staging file is moved.
- No build or test was run. Stage 8 must verify truncation against supported DocumentsProviders, write failures, process death and retry behavior.


## Stage 6 — Retry/checkpoint retention (2026-12-26, source-only)

- Retry remains user-triggered; no automatic retry/backoff loop was introduced. Initial native failure falls back to Cefrium while the original before-download callback is pending. Once that callback is no longer available, the native record becomes Interrupted and can be resumed by the user.
- On ordinary failure during a resumed single-stream transfer, the worker truncates and syncs the partial file back to the previously checkpointed offset, retaining the old validator-backed checkpoint. Bytes received during the failed attempt are not treated as durable progress.
- On ordinary segmented batch failure, the worker retains the last AtomicFile checkpoint and preallocated staging file. Only previously forced and checkpointed ranges count as complete; partially written or uncheckpointed ranges are requested again in full.
- Explicit cancellation, unsafe range responses, invalid checkpoint metadata and failed staging validation still remove the partial state. The coordinator receives durable progress rather than transient bytes after a failed attempt.
- No build or test was run. Stage 8 must exercise failures before/during/after checkpoint writes, process death, disk-full conditions, repeated Resume and cancellation races.


## Stage 6 — Media ownership scope (2026-12-26, source-only)

- The current engine adapter explicitly enables Cefrium media-session support (`browser.setMediaSessionEnabled(true)`). Browser HTML5 audio/video playback remains owned by Chromium/Cefrium; there is no app-owned second player or custom stream-extraction path.
- The current Rust workspace contains `caspian-core`, `caspian-net` and `caspian-jni`; there is no media/playlist crate. A Rust manifest/playlist parser is not currently required by an implemented Caspian feature, so adding one now would be unused scope. Revisit only if an approved custom playlist/manifest feature requires processing outside Chromium.
- Source ownership is therefore complete for current media behavior. Android media-session behavior and playback compatibility remain Stage 8 runtime verification.


## Stage 7 — Split windows, tab operations and profile continuity (2026-12-26, source-only)

**Scope:** `TabWorkspace.kt`, `BrowserTab.kt`, `BrowserSessionManager.kt`, relevant `MainActivity.kt` split/tab callbacks and `BrowserPreferences.kt`/`SettingsActivity.kt` customization paths. No builds or tests.

- `TabWorkspace` owns one shared tab list. Normal tabs persist ID, profile ID, URL, title and renderer-recovery marker; private tabs remain in memory. The selected normal tab is retained while a private tab is selected. Split membership is persisted separately by two stable tab IDs and revalidated against restored normal tabs.
- Split creation requires two distinct normal tabs and no private tabs. Creating a private tab clears split state; selecting a tab outside the pair clears split state. Closing either member invalidates the pair. Reordering tabs does not change pair identity. Closing other tabs removes sessions and tab records for all except the requested tab and cancels a pending download/permission flow belonging to a removed tab.
- Each split pane uses its own tab-ID-keyed browser session and listener. Navigation, title, load state and renderer recovery callbacks update the originating tab; only the selected pane updates the shared address/navigation controls. Profile IDs are retained per tab and passed into the corresponding engine session.
- `BrowserSessionManager` has a two-live-session budget. Split mode uses both slots and closes cached sessions outside the pair; tab metadata remains, so those tabs are recreated when revisited. A private-context keeper consumes one slot and is incompatible with split mode. No session-budget expansion was introduced.
- Appearance palette, custom accent, home-button visibility and compact-toolbar settings are keyed by profile ID. Split-pane headers use each pane's profile; focusing a pane applies that profile's toolbar/customization to shared controls.
- `BrowserMotion` centralizes short native-View entrance/dialog transitions, respects disabled system animations, and does not animate Chromium surfaces. Broader UI polish is not claimed complete.
- No additional source-level defect was established in this bounded pass. Stage 8 must verify split navigation independence, pane focus, renderer recovery, orientation/activity recreation, split-pair restoration, private-mode transitions, cached-session recreation, and visual/touch behavior.


## Stage 7 — Motion helper cleanup (2026-12-26, source-only)

- Reviewed `BrowserMotion.kt`, all `MainActivity` call sites and the browser/tab-overview layouts. Current transitions are limited to native screen entrance, selected tab-card/header emphasis and dialogs; Chromium browser surfaces are not animated. The helper honors Android's disabled-animator setting and cancels prior view-property animation before starting a new entrance.
- Found one redundant operation: `AlertDialog.Builder.showWithMotion()` called `show()` and then passed the already-shown dialog to `BrowserMotion.showDialog()`, which called `show()` again. Changed the extension to call `create()` and let the shared helper show the dialog exactly once.
- No new animation framework, per-frame work, timers, or Chromium-surface transformations were added. Broader visual motion direction remains a UI-review item; actual timing/appearance and reduced-animation behavior remain Stage 8 runtime verification.
- No build or test was run.


## Stage 0 closure checkpoint — 2026-12-26

**Toolchain compatibility evidence update:** The previously selected JDK 25 / Gradle 9.7.1 / AGP 9.4.0 combination is supported by the published version requirements. AGP 9.4 requires Gradle 9.6.0 minimum and JDK 17 minimum; Gradle 9.7.1 supports JDK 25; Cefrium's adoption guidance calls for JDK 25; and AGP 9.4 uses built-in Kotlin with KGP 2.2.10. The app's JVM 17 bytecode target is separate from the JDK used to run Gradle. This closes the version-selection research question, not build verification or wrapper reproducibility. Sources: https://developer.android.com/build/releases/agp-9-4-0-release-notes, https://developer.android.com/build/releases/about-agp, https://docs.gradle.org/9.7.1/release-notes.html, https://docs.gradle.org/9.7.1/userguide/compatibility.html, https://cefrium.com/guides/adopting-cefrium/.

**Current source reference:** `main` at the time of this checkpoint, after the Stage 7 motion helper cleanup and README/roadmap alignment. The initial inventory and migration observations above are historical snapshots; where they conflict with later dated checkpoints, the later checkpoint describes the newer source state.

### Bounded source-audit disposition

The scoped source audits for Stages 1–7 are complete. Their findings and targeted corrections are recorded in the stage sections of this file and in `docs/ROADMAP.md`. Coverage includes:

- Application shell, Activity/session ownership, tab workspace, private-context keeper, renderer recovery, and Activity recreation paths.
- Cefrium adapter boundaries, navigation, permission callbacks/cancellation, download handoff, and media-session ownership (initial API review against 0.23.0; paired 0.24.0 update recorded separately).
- Address/search resolution, navigation state, tab persistence, profile-scoped bookmarks/history, and private browsing data separation.
- Kotlin/Rust profile and operation identity, cookie/authentication boundaries, profile deletion coordination, and native-operation draining.
- Privacy controls, content filtering, site data/cookie metadata handling, private-session cleanup, and Android backup/network declarations.
- Native HTTP download integration, bounded queues, redirect/cookie scope, pause/resume/checkpoint recovery, durable normal-download history, torrent ownership, and SAF publishing.
- Split-window/tab operations, profile customization, and native-View motion helper behavior.

These are source-level findings, not runtime or security certification. No build or test has been run. Stage 8 remains the sole consolidated build, device, compatibility, performance, and runtime/security verification stage.

### Stage 0 setup and supply-chain status

| Item | Current evidence | Status |
|---|---|---|
| Android project configuration | One `:app` module; AGP 9.4.0 in the version catalog; Android compile/target SDK 37 and min SDK 29; Java/Kotlin bytecode target 17. ADR 0004 selects JDK 25 and Gradle 9.7.1. Official compatibility docs confirm AGP 9.4 requires Gradle 9.6.0+, Gradle 9.7.1 supports JDK 25, AGP 9.4 has a JDK 17 minimum, and Cefrium's adoption guidance specifies JDK 25. AGP 9.4 supplies built-in Kotlin/KGP 2.2.10. | Version compatibility documentation cross-checked; wrapper configuration is committed, but invocation and project build remain unverified until Stage 8. |
| Gradle wrapper | Official Gradle 9.7.1 POSIX/Windows scripts and wrapper JAR from the `gradle/gradle` `v9.7.1` source tag are committed. `gradle-wrapper.properties` pins `gradle-9.7.1-bin.zip` and its published SHA-256 checksum. | Wrapper configuration committed; no invocation/build was run. Runtime wrapper and project build verification remain Stage 8. |
| Rust toolchain | Root `rust-toolchain.toml` pins Rust 1.85.1, minimal profile, rustfmt, and the three Android targets. | Source pin present; native compilation remains unverified. |
| cargo-ndk | README pins installation to 3.5.4. A Gradle `verifyCargoNdk` Exec task captures `cargo ndk --version`, rejects output that does not identify both `cargo-ndk` and `3.5.4`, and is a dependency of `buildRustAndroid`. | Source-level version enforcement is committed; execution remains unverified until Stage 8. |
| Cargo workspace | Root workspace contains `caspian-core`, `caspian-net`, and `caspian-jni`; crate direct dependencies are exact-version pinned. | Source inspected. |
| Cargo resolution | Root `Cargo.lock` is committed (lockfile v4, 160 package entries). The pinned Rust 1.85.1 GitHub Actions workflow completed successfully. | Dependency resolution and lockfile commit confirmed; no Rust compilation or tests were run. |
| Gradle resolution | Direct versions are in `gradle/libs.versions.toml`; no Gradle dependency lockfiles or dependency-verification metadata were found in the inspected project configuration. Transitive Android/plugin graph and artifact checksums are not established. | Open. |
| Native Gradle task inputs | `:app:preBuild` invokes cargo-ndk for arm64-v8a, armeabi-v7a, and x86_64. `buildRustAndroid` declares root `Cargo.toml`, `Cargo.lock`, `rust/**`, and `rust-toolchain.toml` as inputs. | Source inspected; task caching/packaging not verified. |
| Cefrium release evidence | Official 0.24.0 NOTICE, SPDX SBOM, signed checksum manifest and detached signature are retained unchanged; GPG signature and standard SDK AAR checksum verify against the signed manifest. The SPDX file is incomplete by its own package comment and has dangling internal IDs; see the dedicated review report. | Artifact authenticity closed; SBOM completeness/correction remains open. |
| Third-party inventory | Target-filtered Cargo metadata and exact license-file archive cover 119 registry packages (210 files, zero packages missing a license/notice file); uncommon expressions have targeted upstream review. The resolved Gradle runtime graph remains open. Published libtorrent4j ABI binaries have been inspected. Codec patent research is documented; legal clearance remains unresolved. | Cargo file collection closed; manual legal review, Gradle resolution and external patent/source gates remain. |
| CI/build instructions | README records prerequisites, the committed wrapper, and the manual Cargo.lock generation workflow. Cargo.lock is committed; Gradle dependency locking/verification and CI execution remain open. | Partially prepared; reproducible Android build CI remains open. |

### Remaining Stage 0 work and stop criteria

1. The official Cefrium 0.24.0 NOTICE, SPDX SBOM, signed checksum manifest and detached signature are now retained and signature-verified; the SDK AAR checksum also matches. Do not modify those signed upstream files. Request a corrected SPDX SBOM: the current file has dangling references and explicitly omits bundled third-party component records in favor of the NOTICE.
2. The paired Cefrium SDK/plugin maintenance decision is now implemented at 0.24.0. Official release notes list no breaking changes to the existing public APIs used by the audited adapter. The published dependency inventory lists Guava 33.7.2-jre, above the plugin's minimum of 31; the app's direct dependency catalog has no Guava declaration. The actual resolved Gradle graph, plugin enforcement, artifact resolution, adapter compilation and package-size impact remain Stage 8 verification items. No build or test was run.
3. The Gradle 9.7.1 wrapper is now committed with the official scripts/JAR and a pinned published distribution checksum. Its first invocation and project build remain unverified until Stage 8.
4. The pinned Rust 1.85.1 `Generate Cargo.lock` workflow completed successfully; root Cargo.lock is committed and declared as an input to `buildRustAndroid`. Gradle now enforces cargo-ndk 3.5.4 before the native build; actual command execution remains Stage 8.
5. Resolve the Gradle dependency graph, add dependency locking and verification metadata, and inventory the resolved runtime/native licenses during the permitted Stage 8 verification. Keep H.264/AAC patent clearance distinct from open-source license attribution.
6. After Stages 0–7 implementation is complete, perform the consolidated Stage 8 build, ABI, runtime, security, compatibility, and performance verification. Do not run builds or tests before then.

**Stop condition for this source-only pass:** The architecture and bounded source-audit records are reconciled. The remaining items require upstream correction/rights confirmation, legal review, Gradle dependency resolution, or Stage 8 verification; no additional source change is justified without that evidence. No build or test was run for this checkpoint.


## Stage 0 Cargo lockfile closure — 2026-12-26
- The pinned Rust 1.85.1 GitHub Actions workflow completed successfully after adding a fetch/rebase step before the lockfile commit. Both dependency resolution and the commit step succeeded.
- The generated root `Cargo.lock` is present on `main`; it records the workspace crates and resolved registry dependencies with checksums.
- `app/build.gradle.kts` now declares the root `Cargo.lock` as an input to `buildRustAndroid`, alongside `Cargo.toml`, `rust/**`, and `rust-toolchain.toml`.
- The workflow is dependency-resolution-only. No Android build, Rust compilation, or tests were run. Subsequent Stage 0 work verified and retained Cefrium release assets/signature/AAR checksum and inspected the published libtorrent4j ABI binaries. The Cefrium SPDX defect, Gradle runtime graph, exact crate license-text review, patent clearance, reproducible CI closure and Stage 8 verification remain open.


## Stage 0 Gradle wrapper closure — 2026-12-26

- Added `gradlew`, `gradlew.bat`, `gradle/wrapper/gradle-wrapper.jar`, and `gradle/wrapper/gradle-wrapper.properties` to `main`.
- The scripts and wrapper JAR were fetched from the official `gradle/gradle` `v9.7.1` source tag. The properties file pins the official `gradle-9.7.1-bin.zip` distribution and published SHA-256 `acd53f1edaf02f1a8ff99879f8a34b302661a057d9b063ae9e35b552f804d20a`.
- `gradlew` has executable Git mode (`100755`). No wrapper invocation, Gradle build, Rust compilation, or test was run. Wrapper execution and project build verification remain Stage 8.
- Cargo.lock closure is also reflected above: the pinned workflow succeeded, and the lockfile is a declared input to the native Gradle task.


## Stage 0 Cefrium 0.24.0 release evidence refresh — 2026-12-26

- The official Cefrium releases page confirms 0.24.0 is the current release, identifies Chromium 158.0.8127.108, and states that each release publishes a version-specific SPDX SBOM, NOTICE and signed SHA-256 manifest. The official verification guide identifies the signature fingerprint as `2A84 0ED0 0DE6 69F4 219B 8B33 02A7 9E3B 8215 1695`.
- The exact required files are `cefrium-sdk-0.24.0-NOTICE.txt`, `cefrium-sdk-0.24.0.spdx.json`, `SHA256SUMS-0.24.0`, and `SHA256SUMS-0.24.0.asc`.
- At this 2026-12-26 checkpoint, direct retrieval of each Codeberg release asset returned inaccessible/internal errors; no file contents, signature or checksum were then verified. This retrieval limitation was superseded on 2026-12-27 when the official files were downloaded, signature-verified and retained unchanged. The later finding is that the signed SPDX file itself is defective/incomplete; see the 2026-12-27 artifact verification checkpoint. Do not synthesize substitute upstream files.
- Official references: https://cefrium.com/releases/ and https://cefrium.com/verify/.


## Stage 0 cargo-ndk version enforcement — 2026-12-26

- Added the Gradle `verifyCargoNdk` task. It captures `cargo ndk --version` and fails unless the output identifies cargo-ndk 3.5.4.
- `buildRustAndroid` depends on this check, so every Gradle path that builds the native JNI library checks the executable actually resolved from PATH before invoking it.
- README installation remains pinned with `cargo install cargo-ndk --version 3.5.4 --locked` and now documents the expected version output.
- This is source-level enforcement only. No Gradle task, wrapper invocation, Android build, Rust compilation, or test was run. Actual enforcement execution remains Stage 8.


## Stage 0 — Direct dependency license inventory checkpoint (2026-12-26)

Inspected the current root/workspace Cargo manifests, Cargo.lock, Gradle version catalog, app dependency declarations, settings repositories and existing third-party notices.

Direct dependencies now documented in `docs/THIRD_PARTY_NOTICES.md`:

- AndroidX AppCompat 1.7.0, MediaRouter 1.7.0, Core 1.16.0 and Browser 1.8.0 — Apache-2.0.
- Android Gradle Plugin 9.4.0 (build-time only) — Apache-2.0.
- libtorrent4j 2.1.0-39 and declared Android ABI artifacts — MIT at the wrapper/artifact metadata level.
- Rust direct crates: Reqwest 0.12.24 (MIT OR Apache-2.0), Tokio 1.48.0 (MIT), bytes 1.10.1 (MIT), JNI 0.21.1 (MIT OR Apache-2.0).
- Cefrium SDK and matching Gradle plugin 0.24.0 — LGPL-3.0-or-later; embedded CEF/Chromium and bundled third-party components carry additional notices.

Important unresolved issue: libtorrent4j 2.1.0-39 release notes identify native components including libtorrent, OpenSSL 3.5.5, Boost 1.90.0 and libdatachannel. The Java/SWIG wrapper's MIT metadata is not sufficient to establish the native binaries' complete license/notice obligations. The exact ABI JARs have since been inspected and their symbol tables corroborate the core static components; exact object-level boundaries and MPL corresponding-source distribution remain open.

The Gradle dependency graph has not been resolved. Cargo.lock, target-filtered Cargo metadata, and an exact license-file archive for all 119 Android-target registry packages are committed (210 files, zero packages missing a license/notice file). Manual review of all license terms/selected alternatives and the Gradle runtime graph remains open. Cefrium release assets/signature/AAR checksum are verified, but its SPDX SBOM has dangling IDs and omits the bundled component records. Codec patent research is complete; legal clearance remains unresolved. No Gradle task, wrapper invocation, build, Rust compilation or test was run; no Stage 8 restriction changed.


## Stage 0 — libtorrent4j native dependency source trace (2026-12-26)

Inspected the exact libtorrent4j 2.1.0-39 source commit `da7d2403f06a0939bc2c51a88e67a6c4a85512ef`, its release changelog, Android build script, `.gitmodules`, and upstream commit trees/license files.

Pinned evidence:
- libtorrent revision: `24a3adf35d3e689bde700371337aad61b160bafa` (from `LibTorrent.revision()`).
- libdatachannel revision: `a4d3211da33bc1114ae50d2dd12f4186b67aaba4`.
- OpenSSL 3.5.5 and Boost 1.90.0 (release changelog).
- libdatachannel nested submodules: libjuice `5948a4162d37bc213d6051b67ee2876ccc5a99a6`, usrsctp `fec583d54493f879d2ae44a743423bf8a04371ab`, plog `94899e0b926ac1b0f4750bfbd495167b4a6ae9ef`, libsrtp `ee1a77c9f9dc02c42bda9901038c500c5efe4cfa`, nlohmann/json `55f93686c01528224f448c19128836e7df245f72`.

Verified upstream license files: libtorrent BSD-style license bundle (including additional file-specific notices); libdatachannel and libjuice MPL-2.0; usrsctp BSD-style; plog MIT; libsrtp BSD-style; nlohmann/json MIT. OpenSSL 3.x uses Apache-2.0; Boost uses Boost Software License 1.0.

Open items after the 2026-12-27 published ABI inspection: exact object-level correlation for every source-list file; final confirmation of optional component boundaries; and a recipient-facing corresponding-source delivery mechanism for MPL-covered libdatachannel/libjuice components. The inspected symbols and pinned build recipe corroborate the core static components, but do not infer every object inclusion solely from submodule presence.

No build, compile, Gradle dependency resolution or test was run.


## Stage 0 — Cargo transitive license metadata workflow (2026-12-26)

Added `.github/workflows/cargo-license-inventory.yml`, triggered by relevant main-branch Cargo/workflow changes and manually via `workflow_dispatch`. It runs `cargo metadata --locked --format-version 1` under Rust 1.85.1, groups locked registry packages by declared license expression, lists packages missing both `license` and `license_file` metadata, and commits the generated Markdown report to `docs/reports/cargo-dependency-licenses.md` on `main`.

This workflow intentionally performs no compilation, build, check, test, Gradle or Android task. The first run generated the report successfully (157 registry packages; zero missing license expression and license_file metadata) but its artifact upload failed because the repository Actions storage quota was exhausted. The workflow was changed to commit the Markdown report directly; the corrected run succeeded and the report is committed at `docs/reports/cargo-dependency-licenses.md`. Declared license metadata is a discovery aid, not legal verification or a replacement for license texts.


## Stage 0 — target-filtered Cargo license metadata result (2026-12-26)

The corrected `.github/workflows/cargo-license-inventory.yml` completed successfully in run `51981859364`. It ran `cargo metadata --locked --format-version 1 --filter-platform` separately for the three configured Android targets and committed `docs/reports/cargo-dependency-licenses.md`.

| Android ABI | Registry packages | Missing both license metadata fields |
|---|---:|---:|
| arm64-v8a | 118 | 0 |
| armeabi-v7a | 118 | 0 |
| x86_64 | 119 | 0 |

This replaces the earlier unfiltered 157-package snapshot as the current Android-targeted metadata result. The workflow performs metadata extraction only: it does not compile, run tests, validate all SPDX expressions, inspect every license text, prove final Rust linkage, or cover Gradle/native binary dependencies. Targeted expression reviews are recorded separately. Exact Cargo license files are retained for all 119 packages (210 files, zero missing); full legal review, Gradle runtime inventory and final Rust linkage remain open. Cefrium release assets are verified, while SBOM structure/completeness and H.264/AAC legal clearance remain open. No build or test was run; Stage 8 remains deferred.


## Stage 0 — Rust dual-license metadata follow-up (2026-12-26)

Reviewed the five slash-form license labels present in the target-specific Cargo inventory. Upstream documentation confirms the dual-license meaning for `cesu8 1.1.0`, `jni 0.21.1`, `serde_urlencoded 0.7.1`, `same-file 1.0.6`, and `walkdir 2.5.1`; references and redistribution notes are recorded in `docs/THIRD_PARTY_NOTICES.md`. `cesu8` specifically notes adapted Rust standard-library code covered by `LICENSE-RUST.txt`; preserve that notice. This does not validate every Cargo license expression or replace inspection/retention of the exact license files in each locked crate archive.


## Stage 0 — libtorrent4j Android build-recipe evidence (2026-12-26)

Inspected the pinned libtorrent4j 2.1.0-39 Android Dockerfile, ABI scripts, wrapper Jamfile, pinned libtorrent Jamfile and pinned libdatachannel Boost.Build Jamfile. The recipe pins NDK r29, Boost 1.90.0 and OpenSSL 3.5.5; produces a shared JNI `libtorrent4j.so` per ABI; statically links libtorrent, try_signal and libdatachannel; and configures libdatachannel with media/WebSocket/libnice disabled, OpenSSL selected, and static usrsctp/libjuice. This is source-level build recipe evidence only, not verification of Maven Central binary contents. `docs/THIRD_PARTY_NOTICES.md` records the evidence and limits.

At this 2026-12-26 checkpoint, published ABI inspection, exact try_signal pin/license and file-specific notice mapping were still open. These were subsequently advanced/closed by the 2026-12-27 follow-up below; exact source/object correlation and MPL corresponding-source distribution remain open. No compilation, build or test was run.


## Stage 0 — try_signal license evidence update (2026-12-26)

- Confirmed the pinned libtorrent4j Android build recipe links `try_signal` statically into the JNI library.
- Retrieved the upstream `arvidn/try_signal` repository's `LICENSE`: BSD 3-Clause, copyright 2016 Arvid Norberg. An independent libtorrent source-package record also classifies `deps/try_signal/*` as BSD-3-Clause.- Updated `docs/THIRD_PARTY_NOTICES.md` to record the BSD 3-Clause attribution and the static-link relationship.
- This checkpoint's limitation was closed on 2026-12-27: the exact `deps/try_signal` gitlink SHA and BSD 3-Clause license were confirmed, file-specific notices were mapped against the configured Android source lists, and published Maven Central ABI binaries were inspected. See the later Stage 0 artifact verification section.
- No build, compilation or test was run.


## Stage 0 — try_signal exact submodule pin confirmed (2026-12-27)

- Queried the Git tree/contents entry for `deps/try_signal` at libtorrent revision `24a3adf35d3e689bde700371337aad61b160bafa`.
- GitHub identifies it as a submodule pinned to `105cce59972f925a33aa6b1c3109e4cd3caf583d`.
- Retrieved `LICENSE` from that exact try_signal revision; it is BSD 3-Clause, copyright 2016 Arvid Norberg.
- Updated `docs/THIRD_PARTY_NOTICES.md`; the earlier uncertainty in the 2026-12-26 checkpoint is now closed.
- This was the state before the 2026-12-27 GitHub Actions artifact-inspection workflow. The exact ABI JARs were subsequently downloaded and inspected; see `docs/reports/libtorrent4j-2.1.0-39-abi-inspection.md`.
- No build, compilation or test was run.


## Stage 0 — libtorrent file-specific source-list review (2026-12-27)

- Inspected the pinned libtorrent `Jamfile` source lists at revision `24a3adf35d3e689bde700371337aad61b160bafa` and the libtorrent4j Android wrapper target configuration.
- The main libtorrent `SOURCES` list includes `puff`, `sha1` and `sha256`; the DHT source list includes `ed25519`, and DHT is enabled by default in the pinned Jamfile. Their file-specific notices are now mapped in `docs/THIRD_PARTY_NOTICES.md`: Mark Adler/puff, Orson Peters/ed25519, Steve Reid/SHA-1 (public domain), and LibTomCrypt-derived SHA-256 (public domain).
- The same license bundle's Boost notice for Python bindings and Apple APSL/BSD notice for `route.h` are not in the Android wrapper's declared source list; their mere presence in LICENSE is not evidence they are linked in the Android build.
- This is source-list/configuration evidence, not proof of exact object inclusion in published ABI binaries. Maven Central JAR/ELF inspection remains open.
- No build, compilation or test was run.


## Stage 0 — H.264/AAC patent research checkpoint (2026-12-27)

- Reviewed Cefrium's current codec policy and component inventory. The selected `cefrium-sdk` variant includes H.264 and AAC; `cefrium-sdk-libre` is a separate royalty-free-codec variant. Cefrium explicitly states that patent responsibility for codecs it distributes rests with the distributor; LGPL redistribution permission does not itself grant codec patent rights.
- Reviewed Via Licensing Alliance's current AVC/H.264 and AAC program descriptions. Their published materials identify decoder/end-user software and mobile products as potentially covered product classes. AAC bitstream distribution is distinguished from distributing an AAC encoder/decoder product.
- Reviewed Android's Compatibility Definition Document warning that Android codec implementations are not represented as free of third-party patents. Device/platform support is not evidence that Caspian's separately distributed app is covered.
- Updated `docs/THIRD_PARTY_NOTICES.md` with the research, limitations and distribution gate.
- **Disposition:** research pass complete; legal clearance is not. Do not claim Caspian is licensed, exempt or royalty-free. Obtain written confirmation of the applicable rights for the intended territories/distribution model, including whether Cefrium has a relevant sublicense or Caspian/the distributor must license independently. Keep the standard SDK only if rights are confirmed; otherwise evaluate `cefrium-sdk-libre` and its media-compatibility impact. No dependency change was made.
- Public patent-pool pages are not a legal determination of Caspian's obligations. No build, compilation or test was run.


## Stage 0 — published Cefrium and libtorrent4j artifact verification (2026-12-27)

- Added a metadata-only GitHub Actions workflow, `.github/workflows/verify-third-party-release-artifacts.yml`, to retrieve and verify the official Cefrium 0.24.0 release assets and inspect the exact published libtorrent4j 2.1.0-39 ABI JARs. It performs no Gradle build, Rust compilation or tests.
- Cefrium: downloaded the official NOTICE, SPDX SBOM, signed SHA-256 manifest and detached signature from the official Codeberg release endpoint. GnuPG reported a good signature and the primary fingerprint matched `2A84 0ED0 0DE6 69F4 219B 8B33 02A7 9E3B 8215 1695`. Downloaded the standard SDK AAR from the same official release and verified its SHA-256 against the signed manifest. Retained all four release metadata assets unchanged under `docs/third-party/cefrium/0.24.0/`.
- Cefrium SBOM review: the signed SPDX 2.2 file has one package record (Chromium 158.0.8127.108), zero file records, and `filesAnalyzed=false`. Its package comment explicitly says bundled third-party components are omitted because their versions are unknown and are instead listed in NOTICE. The NOTICE contains 327 license-notice sections. The SBOM's `documentDescribes` and `CONTAINS` relationship refer to undefined ID `SPDXRef-Package-Chromium`; the declared package ID is `SPDXRef-Package-chromium-engine`. Do not edit the signed file. Request a corrected SPDX file and do not treat the current SBOM as a complete component inventory. The exact review is generated at `docs/reports/cefrium-0.24.0-spdx-review.md`.
- libtorrent4j: downloaded the exact Maven Central ABI JARs for armeabi-v7a, arm64-v8a and x86_64. Each contains `libtorrent4j.so` of the expected ELF architecture, each is marked not stripped, and each has only `libdl.so`, `libm.so` and `libc.so` as dynamic dependencies. SHA-256 values and ELF build IDs are recorded in `docs/reports/libtorrent4j-2.1.0-39-abi-inspection.md`. This is evidence of a statically linked native dependency set; dynamic dependencies alone do not identify every static component.
- Full ELF symbol-table inspection confirms static components in all three ABI binaries: 3,678 libtorrent/torrent matches, 38 libjuice matches, 182 usrsctp matches, 520 SCTP matches, 462/466 Boost matches, and 42/74 OpenSSL-related matches (armv7/arm64 and x86_64 respectively). The binaries also contain source-path strings for Boost, OpenSSL 3.5.5, libjuice, usrsctp and libdatachannel. The try_signal symbol count is zero on armv7 and one on each 64-bit ABI; because static symbols can be inlined/renamed, this does not establish absence on armv7. Exact object-level inclusion of every source-list file and MPL-covered source-delivery compliance remain open; do not overstate the binary evidence.
- The workflow's first iterations exposed and fixed a pathspec/push race and shell-escaping issues; the successful run committed the reports and exact Cefrium metadata. Subsequent workflow revisions add SPDX-reference validation and full ELF symbol-table inspection.
- No Gradle dependency resolution, wrapper invocation, build, Rust compilation or tests were run. Stage 8 remains deferred.


## Stage 0 — exact Cargo license-file collection (2026-12-27)

- Extended the existing target-filtered Cargo metadata workflow with `cargo fetch --locked` and a source-archive collection step. It does not invoke rustc, compile, build, check or test the project.
- The union of the three Android target graphs contains 119 unique registry packages. The generated archive retains 210 license/notice files, and the manifest reports zero packages without a matching license/notice file.
- Archive: `docs/third-party/cargo-android-license-files.tar.gz`. Per-package filenames and SHA-256 hashes: `docs/reports/cargo-license-files-manifest.md`.
- The published `jni-sys-macros 0.4.1` crate archive omitted its license files. The exact MIT and Apache-2.0 texts were retrieved from the matching upstream `jni-rs/jni-sys` workspace commit `809b4c4939a2a581b84aa17018a5033b71c6d435`, retained under `docs/third-party/cargo-supplemental/jni-sys-macros-0.4.1/`, and included in the archive.
- This closes collection/retention of declared Cargo package license files. It does not decide which alternative license Caspian elects, establish that every package is linked into the final JNI library, or replace legal review of all terms and notice obligations. Gradle runtime dependencies remain unresolved until Stage 8.