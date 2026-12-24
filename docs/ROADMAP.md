# Arcane Browser implementation roadmap

A stage is complete only when its implementation, required documentation, and final verification criteria are complete. Verification is intentionally deferred until all implementation stages are complete.

## Stage 0 — Foundation
**Status: Implementation in progress; verification deferred**

- [x] Establish project identity, private repository, and documentation baseline.
- [x] Record Cefrium as initial engine and preserve an engine-agnostic boundary.
- [x] Select Kotlin with native Android Views and XML; exclude Compose.
- [x] Establish one :app module.
- [x] Pin application ID com.revivelabs.arcanebrowser and version 0.1.0.
- [x] Add Gradle settings, version catalog, app configuration, manifest, activity, and layout.
- [x] Add Cefrium 0.23.0 and documented AndroidX runtime dependencies.
- [x] Generate adaptive launcher resources from project artwork.
- [ ] Add Gradle wrapper for 9.7.1.
- [ ] Final build and scaffold verification (deferred).
- [x] Review Cefrium 0.23.0 public API signatures used by the adapter against official API documentation.
- [ ] Verify Cefrium artifact resolution and adapter compilation (deferred).
- [ ] Establish reproducible build/CI instructions.

## Stage 1 — Browser architecture and shell
**Status: Source implementation in progress; verification deferred**

- [x] Define application-owned browser engine/session contract.
- [x] Define tab, profile, and live-session ownership/lifecycle policy, including private-context continuity.
- [x] Implement process-retained workspace and normal-tab metadata persistence; keep private metadata memory-only.
- [x] Implement two-instance manager policy with private-context keeper and normal-tab LRU behavior.
- [x] Implement initial Cefrium adapter behind the engine-neutral contract.
- [x] Own the tab workspace and session manager from ArcaneApplication.
- [x] Connect tab selection/closure/creation to session activation and keeper synchronization.
- [x] Attach active browser surfaces to the browser content host and restore saved URLs after session eviction.
- [x] Connect initial back, forward, home, and address submission controls.
- [x] Implement Arcane identity with premium-minimal visual direction and two-column tab overview.
- [ ] Add URL/search resolution policy and search-engine preference (Stage 3).
- [ ] Final verification after all implementation stages.

## Stage 2 — Cefrium integration
**Status: Source integration in progress; verification deferred**

- [x] Create surface-mode browsers for normal and private tabs.
- [x] Map URL, title, loading, progress, and main-frame load errors to app-owned callbacks.
- [x] Map browser navigation and host lifecycle methods.
- [x] Keep Cefrium SDK types isolated in the adapter package.
- [x] Connect adapter sessions to Activity content and lifecycle.
- [ ] Verify adapter compilation against the resolved 0.23.0 artifact (deferred).
- [ ] Verify private keeper behavior and Activity recreation (deferred).
- [x] Add engine-neutral website permission request and cancellation events.
- [x] Implement Allow this time, Always allow, and Block prompts with profile-scoped normal decisions and temporary private decisions.
- [x] Add Site permissions management for saved allow/block decisions.
- [x] Gate grants on Android runtime permissions where the platform delivers the website request.
- [x] Add user-initiated app-level Location access preauthorization; websites still require a separate per-origin decision.
- [x] Forward renderer termination through the engine-neutral session listener.
- [x] Add per-tab manual recovery state; do not auto-reload after a renderer crash or LRU session recreation.
- [x] Add explicit Reload page action that replaces the dead session and restores the last URL.
- [x] Add engine-neutral download request, progress, and profile-record contracts.
- [x] Connect Cefrium 0.23.0 per-browser download decisions and profile-level observation.
- [x] Add default public Downloads publishing and per-download Android document-picker destination through app-specific staging.
- [x] Add process-owned download coordination and persistent-profile restore after process restart.
- [x] Add download list with pause, resume, cancel, and remove-from-list actions.
- [ ] Verify downloads, SAF providers, process restart, and private-context lifecycle after all stages.
- [x] Enable Cefrium native Android media-session integration for browser audio/video playback and system media controls; media remains inside Chromium.

## Stage 3 — Core browsing
**Status: In progress; Google default and provider selection implemented in source**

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

## Stage 4 — Profiles and customization
**Status: Profile management and per-profile customization implemented in source; motion polish remains**

- [x] Persistent profile registry with stable engine IDs and editable display names.
- [x] Create, rename, select, and delete profiles from the dedicated Settings screen.
- [x] New normal tabs inherit the selected profile; existing tabs retain their assigned profile.
- [x] Keep the built-in Default profile protected from deletion and renaming.
- [x] Block deletion while tabs or active downloads use the profile.
- [x] Delete Cefrium-owned profile data through its public API; honor deferred deletion when the engine has already opened the profile during this process.
- [x] Remove Arcane bookmarks, history, search preferences, and saved website permissions when deleting a profile.
- [x] Scope search provider preference and download observation/history by profile.
- [x] Add an independent Customize profile selector that does not change the profile inherited by new tabs.
- [x] Add per-profile Arcane Violet, Midnight Blue, and Obsidian palettes plus optional custom accent color.
- [x] Add per-profile Home shortcut visibility and compact toolbar spacing while retaining back/forward, tabs, and More.
- [x] Record per-profile appearance and toolbar behavior in ADR 0018.
- [x] Apply the active profile palette to the browser shell, address field, navigation accents, tab-overview surface/actions, and individual tab cards.
- [ ] Complete remaining visual polish and final verification.
- [x] Establish shared restrained motion primitives for screen transitions and screen entrance.
- [x] Apply the shared entrance treatment to AlertDialogs and the selected tab card; respect the system animator setting.
- [ ] Add restrained control feedback motion where it improves clarity; complete motion polish and reduced-motion/accessibility verification.
- [ ] Final profile isolation, deletion, and persistence verification (deferred).

## Stage 5 — Privacy and content control
**Status: Privacy controls implemented in source; final verification deferred**

- [x] Load EasyList and EasyPrivacy through Cefrium's daily-cached filter-list loader.
- [x] Enable request blocking by default for each normal profile, with a per-profile off switch.
- [x] Persist per-profile site exceptions and provide a current-site toggle in More.
- [x] Manage and remove site exceptions from Settings.
- [x] Record the default-on, profile-scoped filtering policy in ADR 0019.
- [x] Add EasyList/EasyPrivacy attribution and dual-license notice in Settings and `docs/THIRD_PARTY_NOTICES.md`.
- [x] Keep private browsing protected by default without persisting private site exceptions.
- [x] Add private-session-only site exceptions; clear them when the final private tab closes, the task finishes, or the process dies.
- [x] Add a confirmed Clear private session action in More; close every private page session before the incognito keeper and clear temporary private permissions, content-protection exceptions, pending download consent, and unfinished private staging data.
- [x] Keep private cookies and site data inaccessible to the persistent Settings manager; use whole-session clearing rather than selective private-data controls (ADR 0021).
- [x] Add profile-scoped site-data inventory and per-site clear actions using Cefrium's profile API.
- [x] Add per-site cookie inspection/deletion through Cefrium's experimental profile cookie manager; display metadata only, never cookie values.
- [x] Profile-scoped website permission decisions; private decisions are ephemeral.
- [ ] Final privacy, filtering, and isolation verification (deferred).

## Stage 6 — Media and downloads
**Status: Browser downloads, media bridge, torrent UI, native engine, and background execution implemented in source; final verification deferred**

- [x] Per-download destination choice: public Downloads default or Android document picker.
- [x] App-specific staging and MediaStore/SAF publishing without broad storage permissions.
- [x] Process-owned profile observation, persistent-profile restore, and independent download lifecycle.
- [x] Download list and pause/resume/cancel/remove controls.
- [ ] Verify normal and private downloads, interrupted/resumed downloads, storage-provider behavior, and process restart (deferred).
- [x] Enable Cefrium native Android media-session integration for browser audio/video playback and system media controls; media remains inside Chromium.
- [x] Select libtorrent4j as the isolated native torrent engine; support magnet links and .torrent files across the configured Android ABIs.
- [x] Define seeding policy: disabled by default; when enabled, stop at the first enabled limit (default ratio 1.0 or 60 minutes). Both limits are independently configurable; at least one must remain enabled (ADR 0022).
- [x] Add folder-preserving torrent destination publishing to MediaStore Downloads or a user-selected SAF folder; automatically publish completed payloads while retaining staging for seeding.
- [x] Add magnet-link entry from the address field and Android VIEW intents; add `.torrent` file selection and Android share/open intents.
- [x] Add torrent records to the Downloads list with progress, pause/resume, remove, and per-torrent destination-folder selection.
- [x] Add durable app-private torrent records, imported `.torrent` metadata copies, per-torrent staging directories, and destination-tree persistence.
- [x] Implement app-owned libtorrent session ownership, asynchronous magnet and `.torrent` addition, alert-driven status snapshots, and pause/resume/remove engine controls.
- [x] Persist libtorrent fast-resume bytes, magnet metadata, and last-known paused progress; request saves when paused or the app backgrounds, and restore active transfers on browser startup.
- [x] Stop the native session when all transfers are paused or complete; restart it on the next add/resume to avoid idle background DHT/session work.
- [x] Enforce seeding disabled-by-default and configured ratio/time limits in the torrent engine; normal peer uploads during download remain unaffected.
- [ ] Verify torrent ingestion, folder publishing, native session lifecycle, fast-resume, seeding enforcement, and process-death recovery (deferred).
- [x] Add Android 14+ user-initiated data-transfer jobs with required network and job notification; schedule only from visible user actions and fall back to a data-sync foreground service if scheduling fails.
- [x] Add Android 10–13 data-sync foreground-service fallback; pause transfers and request resume data when the system stops execution.
- [x] Handle Android 15+ data-sync foreground-service timeout by pausing transfers and stopping the service promptly.
- [ ] Verify JobScheduler/foreground-service execution, notification behavior, system stops, and process recovery on API 29–35+ (deferred).

## Stage 7 — Advanced capabilities
**Status: Source implementation in progress; verification deferred**

- [x] Split view for two normal tabs using the existing two-instance browser budget; stacked in portrait and side-by-side in landscape.
- [x] Persist and restore the split pair by normal tab IDs; focus either pane and use shared navigation controls for the focused tab.
- [x] Keep split view unavailable while private tabs exist; opening private browsing exits split mode and preserves the private-context keeper.
- [x] Add long-press tab actions for reordering, split view, and closing other tabs.
- [ ] Verify split rendering, independent navigation, downloads/permissions, Activity recreation, orientation changes, renderer recovery, and memory usage (deferred).
- [ ] Optional per-profile Tor routing with fail-closed behavior; separate routing/security design and approval required before implementation.

## Stage 8 — Optimization and release
**Status: Planned**

- CPU, memory, startup, page-load, and battery profiling.
- Stability, lifecycle, security, privacy, compatibility, and release verification.

## Working rules

- Implement all planned stages before starting the final verification pass.
- Keep investigations scoped and stop when the decision is supported.
- Prefer minimal, evidence-based changes over speculative abstractions.
- Do not claim features complete without final verification.
- Do not run builds or tests during implementation.
