# Arcane Browser implementation roadmap

A stage is complete only when its exit criteria are verified and documentation is current.

## Stage 0 — Foundation
**Status: In progress**

- [x] Establish project identity, private repository, and documentation baseline.
- [x] Record Cefrium as initial engine and preserve an engine-agnostic boundary.
- [x] Select Kotlin with native Android Views and XML; exclude Compose.
- [x] Establish one :app module.
- [x] Pin application ID com.revivelabs.arcanebrowser and version 0.1.0.
- [x] Add Gradle settings, version catalog, app configuration, manifest, activity, and layout.
- [x] Add Cefrium 0.23.0 and documented AndroidX runtime dependencies.
- [x] Generate adaptive launcher resources from project artwork.
- [ ] Add and verify Gradle wrapper for 9.7.1.
- [ ] Build and verify scaffold in an authorized environment.
- [x] Review Cefrium 0.23.0 public API signatures used by the adapter against official API documentation.
- [ ] Verify Cefrium artifact resolution and adapter compilation against the resolved artifact.
- [ ] Establish reproducible build/CI instructions.

**Exit criteria:** The project builds reproducibly, launcher identity is established, and setup is documented and verified.

## Stage 1 — Browser architecture and shell
**Status: In progress**

- [x] Define initial application-owned browser engine/session contract.
- [x] Define tab, profile, and live-session ownership/lifecycle policy, including private-context continuity.
- [x] Implement process-retained workspace and normal-tab metadata persistence; keep private metadata memory-only.
- [x] Implement two-instance manager policy with a private-context keeper and normal-tab LRU behavior (source implementation; compile/runtime verification pending).
- [x] Implement initial Cefrium 0.23.0 adapter behind the engine-neutral contract (source implementation; compile verification pending).
- [ ] Wire the updated manager into the retained application workspace.
- [x] Approve Arcane identity with premium-minimal visual direction.
- [x] Implement first presentation-only browser shell in native XML.
- [x] Implement two-column tab overview connected to workspace metadata (selection, close, normal/private creation).
- [ ] Connect tab selection to live browser sessions and restore URLs through the engine adapter.
- [ ] Verify layout and assets on device after an authorized build.

## Stage 2 — Cefrium integration
**Status: In progress**

- [x] Create surface-mode browsers for normal and private tabs (source implementation; compile/runtime verification pending).
- [x] Map URL, title, loading, progress, and main-frame load errors to app-owned callbacks; method signatures reviewed against official 0.23.0 API docs.
- [x] Map browser navigation and host lifecycle methods; public method signatures reviewed against official 0.23.0 API docs.
- [x] Keep Cefrium SDK types isolated in the adapter package.
- [ ] Verify adapter compilation against the resolved 0.23.0 artifact.
- [ ] Wire sessions into Activity content and browser controls.
- [ ] Verify permissions, downloads, media, and renderer recovery behavior.

## Stage 3 — Core browsing
**Status: Planned**

- Address bar and search/URL resolution.
- Back, forward, reload, and stop.
- Tabs and tab switching.
- Bookmarks, history, permissions, and essential settings.

## Stage 4 — Profiles and customization
**Status: Planned**

- Independent profiles and profile-specific data.
- Appearance, toolbar, controls, and per-profile preferences.

## Stage 5 — Privacy and content control
**Status: Planned**

- Content/ad filtering, tracking protection, cookie/site-data controls.
- Permissions, private browsing, and per-profile privacy configuration.

## Stage 6 — Media and downloads
**Status: Planned**

- Supported media detection, download manager, progress, and lifecycle handling.

## Stage 7 — Advanced capabilities
**Status: Planned**

- Split-window browsing and advanced tab management.
- Optional per-profile Tor routing with fail-closed behavior.

## Stage 8 — Optimization and release
**Status: Planned**

- CPU, memory, startup, page-load, and battery profiling.
- Stability, lifecycle, security, privacy, compatibility, and release verification.

## Working rules

- Keep investigations scoped and stop when the decision is supported.
- Prefer minimal, evidence-based changes over speculative abstractions.
- Do not claim features complete without verification.
- Do not run builds or releases without explicit authorization.
