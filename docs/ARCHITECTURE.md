# Architecture

**Status:** Initial Android scaffold, engine-neutral contracts, Cefrium 0.23.0 surface adapter, tab workspace, and bounded session manager are implemented in source. The adapter's used public API signatures have been reviewed against the official 0.23.0 reference; binary compilation, UI/session wiring, and runtime verification remain pending.

## Goals
- Android-first delivery.
- High performance and predictable resource use.
- Modular responsibilities without unnecessary abstraction.
- Extensive customization without unrelated subsystem coupling.
- A genuinely engine-agnostic browser boundary.
- Privacy and profile isolation designed into ownership boundaries.

## Android baseline

One Gradle application module (:app), Kotlin, and native Android Views/XML. Application ID: com.revivelabs.arcanebrowser; initial version: 0.1.0 / code 1. Baseline: minSdk 29, compileSdk 37, targetSdk 37, JDK 25, Gradle 9.7.1, AGP 9.4.0. AGP 9 built-in Kotlin support is used; the legacy org.jetbrains.kotlin.android plugin is not applied. App-owned bytecode initially targets JVM 17; JDK 25 is required to read Cefrium's published Java 25 classes.

Cefrium SDK/plugin are pinned to 0.23.0. Documented ABIs: arm64-v8a, armeabi-v7a, x86_64. Maven repository: https://maven.cefrium.com. Recheck requirements before upgrades. Cefrium is pre-1.0 and its public API may change between minor releases.

## Engine boundary

Cefrium is the selected initial engine, not the architecture itself. The application-owned contract lives in engine/api; Cefrium-specific classes, lifecycle behavior, storage formats, and assumptions must not leak into browser-domain or UI code. The contract covers session creation, rendering View, navigation, loading/navigation state, host pause/resume, and close.

The initial adapter lives in engine/cefrium. It creates surface-mode Cefrium browsers, maps navigation/loading/title callbacks to app-owned listener events, uses named Cefrium profiles for normal tabs, and creates private browsers through Cefrium's incognito surface API. Its used public method and callback signatures have been reviewed against Cefrium 0.23.0 documentation. Activity reattachment uses Cefrium's experimental moveToActivity(Activity) API and remains isolated in the adapter. This documentation review does not replace compilation against the resolved artifact.

Future engines must be evaluated on capabilities, Android/web compatibility, performance, security, licensing, and maintenance. No future engine is preselected.

## UI technology and visual direction

Use native Android Views with XML layouts. Jetpack Compose is not part of the initial stack.

The approved direction is Arcane identity with premium minimalism: near-black cool surfaces, restrained violet accents, low-contrast separation, compact familiar browser controls, and portal-inspired identity used selectively. Avoid pervasive glow, neon, decorative gradients, and visual clutter. The first shell uses a compact brand/profile row, address/search field, spacious home canvas, and bottom navigation.

Tab overview direction: a dedicated two-column card grid on phones, quiet page previews/placeholders, subtle violet active-tab cue, compact close affordances, and a clear new-tab action. Private tabs are visually distinguishable but retain the same overall visual system.

## Tabs, profiles, and lifecycle

Durable tab metadata is separate from live engine sessions. A tab has an app-owned ID, profile context, private flag, last known URL/title, and ordering/selection metadata. A live session is an expendable resource owned by the workspace, not the durable identity of the tab.

Use a global budget of two live Cefrium browser instances. With no private tabs, both slots may hold tab sessions (active plus one recently used inactive tab). While any private tabs exist, reserve one slot for a hidden, unattached private-context keeper browser; the remaining slot is used by the active tab page, and inactive page sessions are restored from their last URLs when revisited. The keeper preserves Cefrium's shared in-memory incognito context across private tab-session eviction. Create it when the first private tab opens and close it only after the final private tab closes. It is not a user-visible tab and must not load user content.

Normal tabs use named persistent profiles; the default ID is default. Private tabs share Cefrium's isolated in-memory incognito context and are excluded from durable tab restore storage. This policy trades one warm page slot for private-data continuity while keeping the total browser-instance budget at two. The keeper's unattached lifecycle behavior must be verified against the actual SDK/runtime before relying on it; if it fails, stop and reassess rather than silently allowing private data loss.

Persistent profile deletion closes all sessions using that profile before deleting engine-owned data. The app must never edit or delete Cefrium profile directories directly.

A retained workspace owner coordinates metadata and sessions. Activities attach/detach the visible surface and forward pause/resume. On Activity recreation, the adapter rebinds the surface through Cefrium's experimental moveToActivity(Activity). Process death destroys live sessions; restore metadata and recreate normal pages from last URLs.

## Initial source organization

Keep one app module. Organize by responsibility:
- engine/api: application-owned engine contracts and navigation state.
- engine/cefrium: Cefrium adapter.
- browser: browser-level state and navigation coordination.
- tabs, profiles, bookmarks, history, downloads, privacy, settings, storage: feature/data responsibilities.
- ui: screens, reusable Views, XML layouts, and presentation resources.

These are package responsibilities, not a commitment to create a Gradle module per feature. Extract modules only for a concrete dependency, build-time, isolation, or maintainability benefit.

## Current implementation boundary

The Activity renders the Arcane home shell and a tab overview backed by an Application-retained TabWorkspace. Normal-tab metadata (ID, profile ID, last URL, title, and selected normal tab) is persisted in app-private SharedPreferences. Private-tab metadata remains process-memory-only and is excluded from restore storage. The tab overview supports selecting, closing, and creating normal/private tab metadata. It currently displays text previews rather than live thumbnails.

The engine-neutral contract, Cefrium surface adapter, bounded LRU manager, and hidden private-context keeper are implemented in source. The manager is not yet instantiated by ArcaneApplication or wired to MainActivity. Its synchronization API must be wired to workspace changes and new Activity instances before private tabs are integrated. Keeper synchronization rebinds its detached browser host after Activity recreation. Keeper behavior with an unattached Cefrium incognito browser remains subject to runtime verification. The adapter's used Cefrium 0.23.0 API signatures have been checked against the official reference, but compilation against the resolved artifact remains pending. The adapter maps Cefrium navigation, loading, progress, errors, and title callbacks into app-owned events; it also handles surface attachment, Activity transfer, lifecycle, and close. The manager is not yet instantiated by ArcaneApplication or wired to MainActivity. The address field, browser navigation controls, and tab-to-page rendering remain presentation-only. No build or device verification has been performed.
