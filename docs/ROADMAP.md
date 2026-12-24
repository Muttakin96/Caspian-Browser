# Arcane Browser implementation roadmap

Status labels: **Planned**, **In progress**, **Complete**, **Blocked**. A stage is complete only when its exit criteria are verified and its documentation is current.

## Stage 0 — Foundation
**Status: In progress**

- [x] Establish project identity and repository baseline.
- [x] Record the selected initial engine and engine-agnostic requirement.
- [x] Establish continuous documentation requirements.
- [x] Select native Android Views with XML layouts; Compose is excluded from the initial plan.
- [x] Propose application ID: `com.revivelabs.arcanebrowser`.
- [x] Define a single-app-module starting structure with responsibility-based packages.
- [x] Verify Cefrium 0.23.0 documented baseline: minSdk 29, compileSdk 37, JDK 25, Gradle 9.7.1, AGP 9.4; ABIs arm64-v8a, armeabi-v7a, x86_64.
- [ ] Confirm application ID and versioning policy in project configuration.
- [ ] Pin and verify the complete Kotlin/AGP/JDK/Gradle toolchain in the project scaffold.
- [ ] Verify Cefrium 0.23.0 integration and its View-based API against the actual artifact.
- [ ] Add the approved Arcane artwork as the launcher icon source and generate Android icon assets.
- [ ] Establish reproducible build and verification instructions.

**Exit criteria:** The project baseline and unresolved decisions are documented; the Android project structure and launcher identity are established; setup/build steps are reproducible.

## Stage 1 — Browser architecture and application shell
**Status: Planned**

- Define browser-domain state and lifecycle ownership.
- Define the engine contract and adapter boundary.
- Separate UI, browser state, storage, networking policy, and engine integration.
- Build the initial navigation and browser shell.

**Exit criteria:** The application shell works without leaking engine-specific types into browser-domain or UI contracts.

## Stage 2 — Cefrium integration
**Status: Planned**

- Verify Cefrium distribution, Android compatibility, licensing, and integration requirements.
- Implement the Cefrium engine adapter.
- Connect navigation, rendering, loading state, permissions, and lifecycle handling.
- Verify recovery and error behavior.

**Exit criteria:** Real websites load reliably through the engine adapter on the agreed Android baseline.

## Stage 3 — Core browsing
**Status: Planned**

- Address bar and search/URL resolution.
- Back, forward, reload, and stop.
- Tabs and tab switching.
- Bookmarks and history.
- Site permissions and essential settings.

**Exit criteria:** The browser supports ordinary daily browsing with predictable state persistence.

## Stage 4 — Profiles and customization
**Status: Planned**

- Independent profiles and profile-specific data.
- Appearance, toolbar, and control customization.
- Per-profile preferences.

**Exit criteria:** Profile isolation is verified and customization does not cause avoidable performance overhead.

## Stage 5 — Privacy and content control
**Status: Planned**

- Content/ad filtering and tracking protection.
- Cookie and site-data controls.
- Permission controls and private browsing.
- Per-profile privacy configuration.

**Exit criteria:** Privacy controls work as documented without unnecessarily breaking ordinary sites.

## Stage 6 — Media and downloads
**Status: Planned**

- Media detection where supported.
- Download manager and progress.
- Background download behavior and file handling.

**Exit criteria:** Downloads are reliable, observable, and correctly managed across lifecycle changes.

## Stage 7 — Advanced capabilities
**Status: Planned**

- Split-window browsing.
- Advanced tab management.
- Optional Tor routing per profile, with fail-closed behavior.
- Further advanced browser controls.

**Exit criteria:** Advanced features are verified independently, including profile isolation and routing failure behavior.

## Stage 8 — Optimization and release
**Status: Planned**

- CPU, memory, startup, page-load, and battery profiling.
- Stability, lifecycle, security, and privacy verification.
- Android compatibility testing.
- Release packaging and release documentation.

**Exit criteria:** A stable release candidate meets documented performance, compatibility, and security criteria.

## Working rules

- Complete and verify a stage before treating its exit criteria as satisfied.
- Keep investigations scoped to a concrete question and a practical stopping point.
- Prefer minimal, evidence-based changes over speculative abstractions.
- Do not claim a feature is complete without verification.
- No build or release is implied by planning work; builds require explicit authorization.
