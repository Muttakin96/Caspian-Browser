# Architecture

**Status:** Initial Android scaffold, engine-neutral contracts, Cefrium 0.23.0 surface adapter, tab workspace, bounded session manager, and first Activity/session integration are implemented in source. Compilation against the resolved artifact and runtime verification remain pending.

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

Cefrium is the selected initial engine, not the architecture itself. The application-owned contract lives in engine/api; Cefrium-specific classes, lifecycle behavior, storage formats, and assumptions must not leak into browser-domain or UI code. The contract covers session creation, rendering View, navigation, loading/navigation state, renderer termination, website permission requests and cancellation, host pause/resume, and close.

The initial adapter lives in engine/cefrium. It creates surface-mode Cefrium browsers, maps navigation/loading/title callbacks to app-owned listener events, uses named Cefrium profiles for normal tabs, and creates private browsers through Cefrium's incognito surface API. Its used public method and callback signatures have been reviewed against Cefrium 0.23.0 documentation. Activity reattachment uses Cefrium's experimental moveToActivity(Activity) API and remains isolated in the adapter. This documentation review does not replace compilation against the resolved artifact.

Future engines must be evaluated on capabilities, Android/web compatibility, performance, security, licensing, and maintenance. No future engine is preselected.

## UI technology and visual direction

Use native Android Views with XML layouts. Jetpack Compose is not part of the initial stack.

The approved direction is Arcane identity with premium minimalism: near-black cool surfaces, restrained violet accents, low-contrast separation, compact familiar browser controls, and portal-inspired identity used selectively. Avoid pervasive glow, neon, decorative gradients, and visual clutter. The shell uses a compact brand/profile row, address/search field with an adjacent reload/stop control, a thin page-progress indicator, spacious home canvas, and bottom navigation.

Tab overview direction: a dedicated two-column card grid on phones, quiet page previews/placeholders, subtle violet active-tab cue, compact close affordances, and a clear new-tab action. Private tabs are visually distinguishable but retain the same overall visual system.

## Tabs, profiles, and lifecycle

Durable tab metadata is separate from live engine sessions. A tab has an app-owned ID, profile context, private flag, last known URL/title, and ordering/selection metadata. A live session is an expendable resource owned by BrowserSessionManager, not the durable identity of the tab.

Use a global budget of two live Cefrium browser instances. With no private tabs, both slots may hold tab sessions (active plus one recently used inactive tab). While any private tabs exist, reserve one slot for a hidden, unattached private-context keeper browser; the remaining slot is used by the active tab page, and inactive page sessions are restored from their last URLs when revisited. The keeper preserves Cefrium's shared in-memory incognito context across private tab-session eviction. Create it when the first private tab opens and close it only after the final private tab closes. It is not a user-visible tab and must not load user content.

Normal tabs use named persistent profiles; the built-in default ID is `default`. `BrowserProfileStore` persists stable Cefrium-compatible IDs, display names, and the profile selected for future normal tabs. New normal tabs inherit that selected profile; existing tabs retain their saved profile ID. Profile creation and rename change only Arcane metadata, not the engine ID. The built-in Default profile cannot be renamed or deleted. Private tabs share Cefrium's isolated in-memory incognito context and are excluded from durable tab restore storage. This policy trades one warm page slot for private-data continuity while keeping the total browser-instance budget at two. The keeper's unattached lifecycle behavior must be verified against the actual SDK/runtime before relying on it; if it fails, stop and reassess rather than silently allowing private data loss.

Persistent profile deletion is available in Settings only when no normal tab or active download uses the profile. Arcane calls the engine-neutral profile-deletion contract; the Cefrium adapter delegates to `CefriumProfile.delete(id)`. A false return means Cefrium has accepted deletion for the next process start because it already opened that profile during this run. Arcane never edits or deletes Cefrium profile directories directly. Deletion also removes Arcane's bookmarks, history, saved website permissions, and profile-specific search preference.

ArcaneApplication owns TabWorkspace and BrowserSessionManager. MainActivity activates the selected tab, attaches its session surface to the browser content host, forwards Activity pause/resume, detaches sessions on configuration recreation, and closes all sessions when the Activity is finishing. The workspace also clears private-tab metadata on task finish so a later Activity instance cannot recreate private tabs after their in-memory context has been destroyed. The manager replaces per-session listener delegates on activation and clears Activity-owned delegates when surfaces detach, avoiding stale Activity references. On Activity recreation, the adapter rebinds the surface through Cefrium's experimental moveToActivity(Activity). Process death destroys live sessions; restore normal metadata and recreate normal pages from last URLs.

## Renderer crash recovery

Cefrium renderer termination is forwarded through an engine-neutral listener event. The process-owned session-manager callback marks the tab before forwarding to the Activity delegate, so the recovery marker is retained even while the Activity listener is detached for recreation. Arcane marks the affected tab as requiring recovery and displays an inline Reload page action; it does not automatically reload. The marker remains with the tab across tab switches and is persisted for normal tabs. Choosing Reload page closes the dead session, clears the marker, creates a fresh session, and restores the last known URL. Navigating elsewhere or choosing Home also clears the marker. A tab marked for recovery must not load its URL when its session is recreated by LRU eviction. Private recovery markers remain memory-only with private tab metadata. Cefrium documents this callback on Android 11 and later; Android 10 may not report some early renderer deaths. See ADR 0013.

## Bookmarks and history

`storage/BrowserDataStore` uses Android SQLite to store bookmarks and browsing history locally, separated by profile ID. History is recorded after successful page loads and capped at the latest 500 entries per profile. Private-tab page loads are never written to history, and private tabs cannot add bookmarks. Existing normal-profile bookmarks and history remain readable while a private tab is active. The current More menu provides add-bookmark, bookmarks, history, and profile-scoped history clearing; selecting an entry navigates the active tab.

## Search preferences

`settings/SearchEngine` defines the supported search providers and query URL construction. `BrowserPreferences` stores the selected provider per profile in app-private SharedPreferences; Google is the fallback when no preference has been saved or a stored value is invalid. The dedicated Settings screen exposes profile selection for future normal tabs, profile management, and a compact single-choice provider picker for the selected profile. No first-launch prompt is shown. The More menu contains immediate browsing actions and a Settings entry; search engine and saved site-permission management live on the Settings screen. Location access remains a More action because it is an immediate Android prerequisite rather than a persistent website preference.

## Ads and tracker protection

Cefrium loads the EasyList and EasyPrivacy filter lists through its daily-cached loader from the Application startup path. The lists are downloaded outside the APK and parsed by Cefrium; request matching is performed inside the engine rather than by app-side per-request Java work. Blocking is enabled by default for normal browser instances and can be disabled per profile with the browser-level switch. Profile site exceptions are stored by Arcane and applied to the matching CefriumProfile at session creation and when changed from the active tab's More menu. Settings lets the user choose a protection profile, toggle protection, and remove exceptions. A site exception exempts the entire host and its subdomains, as defined by Cefrium. Private sessions keep protection enabled and do not persist exceptions. Filter-list availability is required for actual blocking; until the lists load successfully, the setting remains enabled but no list-based requests can be blocked.

Torrent downloads are planned for Stage 6. The planned scope includes magnet links and .torrent files integrated with Arcane's download UI; the BitTorrent engine/library, seeding policy, and Android background execution model remain undecided.

The application-owned session contract also exposes content-protection enablement and profile exception updates without exposing Cefrium types. The Cefrium adapter maps these controls to per-browser blocking and the profile's site-exception collection.

## Site data and cookies

The engine-neutral BrowserEngine exposes profile-scoped site-data inventory and clear operations through BrowserSiteData. Cefrium maps these to CefriumProfile.listSiteData and clearSiteData. Settings lists each site's reported storage size and cookie count for the selected normal profile and offers an explicit per-site clear action. Clearing removes cookies, local/session storage, IndexedDB, Cache Storage, service workers and other site-owned stores. Chromium's shared HTTP cache is not attributed to a site and is not included. Individual cookie inspection/deletion is exposed through an engine-neutral BrowserCookie model. The Cefrium adapter uses the experimental profile cookie manager. Settings shows cookie name, domain, path, expiry class, SameSite, Secure and HttpOnly metadata, but never displays cookie values. Deletion uses Cefrium's URL-plus-name operation; if a site has multiple matching cookies with the same name, the engine may remove more than one. The shared HTTP cache remains outside per-site storage clearing.

The More menu exposes a confirmed Clear private session action whenever private tabs exist. Confirming it closes every private page session before closing the hidden incognito keeper, removes all private-tab metadata, clears temporary website permission decisions and content-protection exceptions, cancels a pending private download-destination request, and discards unfinished private staging files through the download coordinator. Normal tabs and persistent profile data are retained. Automatic cleanup still runs when the final private tab closes, the task finishes, or the process dies.

Private browsing does not appear in persistent Settings inventory and its site data remains in the in-memory incognito profile. Current-session private content-protection exceptions are held only in ArcaneApplication memory and applied to the shared incognito profile; they are cleared when the final private tab closes, the task finishes, or the process dies. Private cookie/site-data inspection and clearing controls remain future work.

## Website permissions

Website permission requests use an application-owned request model; Cefrium request objects and permission enums remain isolated in `engine/cefrium`. The first-request prompt offers Allow this time, Always allow, and Block. Normal-profile decisions are stored by profile, exact origin, and permission type. Private decisions are process-memory-only and are cleared when the final private tab closes. The Settings screen's Site permissions view lets users return a saved decision to Ask every time or change it to Allow or Block for the selected profile.

Android runtime permissions are separate from website consent. For permission requests Cefrium delivers to Arcane, the app requests required Android permissions only after the user chooses an allow action, and it persists Always allow only after Android prerequisites succeed. Geolocation is an exception: Cefrium 0.23.0 refuses it before the website permission callback if Android location permission is absent or device location is disabled. Arcane therefore exposes an explicit Location access action in More options to request Android location permission before a site asks; device location must also be enabled. This OS-level preauthorization remains separate from the per-origin website decision. Clipboard reads can also be refused before the callback when the page is not focused; only the active visible page is intended to request them.

## Downloads

The selected behavior is to save to the public Android Downloads collection by default, under an Arcane Browser folder, while offering a per-download Android document picker destination. Cefrium's download callback accepts a filesystem path, whereas Android's Storage Access Framework returns a content URI. Arcane therefore stages downloads in app-specific external storage and copies completed files to MediaStore or the selected URI; broad storage permissions are not required. The per-download prompt offers Save to Downloads, Choose another location, and cancellation. The app-owned download request and profile-record contracts keep Cefrium types inside the adapter. An Application-owned BrowserDownloadCoordinator observes each registered persistent profile independently of the initiating browser and Activity, restores profile download lists, and publishes completed staging files. Private-profile observation and destination metadata exist only in process memory while the private context exists; private records are not included in persistent download history. Completed files explicitly saved by the user remain in the selected destination, but unfinished private staging files are discarded when the final private context closes or the process restarts. Private SAF write grants are not persisted. The Downloads view exposes pause, resume, cancel, and remove-from-list actions. Destination metadata is retained across Activity/process recreation so completed and resumed downloads can be published to the user's selected destination. See ADR 0014.

## Per-profile appearance and toolbar preferences

Appearance and toolbar preferences are keyed by stable browser profile ID, independently of the profile selected for future tabs. Settings has a separate Customize profile selector, so changing the customization target does not change new-tab behavior. Each profile can select Arcane Violet, Midnight Blue, or Obsidian and optionally override the palette accent with a six-digit hex color. Initial toolbar options control the Home shortcut and compact spacing; back, forward, tabs, and More remain available. Private tabs use the built-in Default appearance because their browsing context has no persistent profile ID. Palette application covers the active browser shell, address field, navigation accents, tab-overview surface and actions, and each tab card using that tab's own profile palette. Settings remains a neutral management surface; changing a palette applies when a tab from that profile is active. Component-level verification is deferred with the rest of final verification.

## Motion and interaction

Use a small shared native-View motion helper rather than introducing an animation framework. Screen changes use a restrained fade/scale entrance with a short ease-out curve; activity content uses the same entrance treatment. Respect the Android animator duration scale by skipping custom motion when system animations are disabled. Motion should communicate hierarchy and state, not decorate every interaction. Keep durations short, avoid large directional movement, glow, and perpetual animation, and do not animate expensive browser surfaces or trigger work during background states. AlertDialogs use the shared fade/scale entrance, and only the selected tab card is animated when the overview is rendered to avoid animating every card in a large tab collection. Sheets and control feedback remain to be considered. Motion polish and reduced-motion behavior remain part of final verification.

## Initial source organization

Keep one app module. Organize by responsibility:
- engine/api: application-owned engine contracts and navigation state.
- engine/cefrium: Cefrium adapter.
- browser: browser-level state and navigation coordination.
- tabs, profiles, bookmarks, history, downloads, privacy, settings, storage: feature/data responsibilities.
- ui: screens, reusable Views, XML layouts, and presentation resources.

These are package responsibilities, not a commitment to create a Gradle module per feature. Extract modules only for a concrete dependency, build-time, isolation, or maintainability benefit.

## Current implementation boundary

The Application retains the tab workspace, profile registry, session manager, and process-owned download coordinator. Normal-tab metadata (ID, profile ID, last URL, title, and selected normal tab) is persisted in app-private SharedPreferences. Restore skips malformed entries, missing/blank IDs, and duplicate IDs while retaining other valid saved tabs. The last selected normal tab is retained while a private tab is active. Closing the final private tab or finishing the browser task returns selection to that normal tab when it still exists; process restoration also returns to it without persisting private selection or metadata. Private-tab metadata remains process-memory-only and is excluded from restore storage. The two-column tab overview selects, closes, and creates normal/private tabs. Normal-tab restoration is metadata-based: stable tab ID, profile ID, ordering, selected normal tab, last known URL/title, and renderer-recovery marker are restored. Recreated sessions navigate to the last URL; browser back/forward history, JavaScript heap, form input, media playback, and in-page scroll position are not guaranteed after session eviction or process death, as recorded in ADR 0007. Selecting a tab now activates its engine session; newly created sessions restore their last saved URL and their surface is attached to the browser content host. Back, forward, home, reload, and stop are connected to the active session. Back/forward controls reflect the current navigation state; address focus selects the current text, and page loading is shown through a restrained progress line. Address submission distinguishes HTTP(S) URLs and domain-like hosts from plain-text queries. Plain text is sent to the selected search provider. Google is the initial default; users can choose Google, Bing, DuckDuckGo, or Brave Search in Settings, with the selection scoped to the selected profile. The selection is persisted in app-private preferences per profile.

The manager implements bounded LRU retention and the private-context keeper. The keeper is synchronized when private tabs are created/closed and when a new Activity takes ownership. It remains an unverified design assumption that a detached Cefrium incognito browser reliably preserves shared private state. The Cefrium adapter's public API signatures have been reviewed against the 0.23.0 reference, but compilation against the resolved artifact remains pending. Website permission requests are mapped through the engine-neutral listener, with normal-profile persistence, private in-memory decisions, a three-choice prompt, Android runtime permission checks, and a Site permissions management view. Renderer termination is also mapped through the engine-neutral listener; affected tabs retain a recovery marker and wait for explicit user reload rather than silently reloading after a crash. Geolocation has a separate Location access action because Cefrium refuses it before the website callback when OS location permission or device location is unavailable. No build or device verification has been performed; all verification is deferred until implementation stages are complete.
