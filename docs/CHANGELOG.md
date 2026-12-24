# Changelog

## 2026-12-24

- Added source-level split browsing for two normal tabs without increasing the two-instance Chromium budget. Portrait uses stacked panes and landscape uses side-by-side panes; pane focus controls shared navigation. Split pairs restore from normal tab metadata and are disabled while private tabs exist. Added long-press tab actions for reordering, split view, and closing other tabs. Runtime and memory verification remain deferred; no builds or tests run.

- Added Android background execution for torrents: API 34+ User-Initiated Data Transfer Job with notification and required network, plus data-sync foreground-service fallback for API 29–33 and when UIDT scheduling fails. System stops pause transfers and request resume data; Android 15+ data-sync timeout is handled. Both background notifications include a pause-all action, duplicate job scheduling is suppressed, and staging deletion waits for libtorrent's removal alert. Explicit pauses disable libtorrent auto-management so torrents cannot silently restart; completion is paused immediately when seeding is disabled. Resume snapshots use atomic replacement and cached metadata avoids repeated JSON parsing. The native session stops when all transfers are paused or complete and restarts on the next add/resume. Last-known progress is retained for paused/completed items without repeated unchanged preference writes. Execution behavior remains unverified; no builds or tests run.

- Connected torrent transfers to the Downloads list. Added magnet-link entry through the address field and Android VIEW intents, `.torrent` file picker/open/share handling, live progress snapshots, pause/resume/remove actions, and per-torrent SAF folder selection. Completed payloads are automatically published through MediaStore or the selected folder while staging remains available for seeding. Background execution and final verification remain pending.

- Added an Application-owned libtorrent session manager with asynchronous magnet and `.torrent` additions, alert-driven status snapshots, and engine-level pause/resume/remove controls. Added fast-resume and resolved magnet metadata persistence; save requests run when a torrent is paused or the app backgrounds, and active records are queued for restoration on browser startup. Enforced seeding-off-by-default plus configured ratio/time limits. Downloads UI and Android background execution remain pending; no builds or tests run.

- Added `TorrentStore` for durable torrent source records, imported `.torrent` metadata, isolated staging directories, resume-data path allocation, and persisted per-torrent SAF destination selection. Native libtorrent sessions and fast-resume serialization are still pending.

- Added a folder-preserving torrent publisher. Completed torrent directory trees can be copied to `Downloads/Arcane Browser/<torrent name>` or to one user-selected SAF folder, retaining subdirectories. Torrent session and UI integration remain pending.

- Enabled Cefrium native Android media sessions for browser media playback and system media controls. Added libtorrent4j 2.1.0-39 Java and Android native artifacts for arm, arm64, and x86_64. No build or ABI packaging verification run.

- Added global torrent seeding preferences in Settings. Seeding is off by default; enabled seeding uses configurable ratio and time limits, defaulting to 1.0 and 60 minutes. At least one limit must remain active. Recorded libtorrent4j selection, native media-session direction, and Android transfer lifecycle in ADR 0022.


- Decided that private cookies and site data will not have a separate inspection/deletion interface. The regular Settings site-data manager remains limited to normal profiles; private data is cleared as a whole through Clear private session or by ending the private session (ADR 0021).
- Added a confirmed Clear private session action to More. It closes all private tabs and their page sessions before the incognito keeper, clears temporary private permissions and protection exceptions, cancels pending private download consent, and discards unfinished private staging data. Normal tabs and persistent profile data are retained.

## 2026-12-24

- Added profile-scoped site-data inventory and per-site clearing in Settings. Added per-site cookie inspection and deletion through Cefrium's experimental profile cookie manager; cookie values are never displayed.
- Added in-memory private-session site exceptions for content protection. They are shared across private tabs and cleared when the final private tab closes, the task finishes, or the process dies.
- Added an in-app Filter list credits notice and `docs/THIRD_PARTY_NOTICES.md` for EasyList/EasyPrivacy attribution and dual-license terms. No builds or tests run.

- Added EasyList and EasyPrivacy loading through Cefrium, with ads/tracker blocking enabled by default per normal profile. Added profile-specific enable/disable controls, site exceptions, a current-site More-menu toggle, and exception management in Settings. Private sessions keep protection enabled and do not persist exceptions.
- Added torrent downloads to the Stage 6 plan: magnet links and .torrent files integrated with the download manager. Engine/library choice, seeding policy, and Android background execution remain design decisions.
- Added ADR 0019 for default-on, profile-scoped ads and tracker protection.

- Added independent per-profile customization selection, three appearance palettes, optional custom accent color, Home shortcut visibility, and compact toolbar spacing. These settings do not alter the profile selected for new tabs. Recorded the scope in ADR 0018.
- Applied the active profile palette to the browser shell, address field, toolbar/navigation icons, tab-overview surface/actions, and each tab card according to its own profile. Final verification remains deferred.

- Added a shared native-View motion foundation for browser/tab screen transitions and Settings entrance. AlertDialogs and the selected tab card use the same restrained fade/scale entrance; system animator settings are respected. Motion polish remains in progress; no builds or tests run.


- Hardened normal-tab metadata restoration to skip malformed entries and duplicate or missing tab IDs while retaining other valid saved tabs.

- Extended private-tab exit handling to return to the previously selected normal tab when the final private tab closes or the browser task finishes, provided that normal tab still exists.

- Preserved the last selected normal tab when a private tab becomes active. Private selection remains memory-only, while process restoration can return to the previous normal tab. Source-only change; verification remains deferred.

- Added a dedicated Settings screen, opened from the More menu. Moved search-engine selection and saved site-permission management into Settings; kept page actions, downloads, history clearing, and Android Location access in More. Existing search preference storage and permission decisions are reused. Source implementation only; verification remains deferred.

- Added engine-neutral download request, progress, profile-record, and control contracts; connected Cefrium 0.23.0 per-browser and profile-level download APIs through the adapter.
- Added an Application-owned download coordinator that tracks profile downloads independently of tab/Activity lifetime and restores persistent-profile records on process start.
- Added default public Downloads publishing and per-download Android document-picker destination, using app-specific staging and MediaStore/SAF copy without broad storage permissions.
- Added Downloads history with pause, resume, cancel, and remove-from-list actions. Private download destinations remain memory-only, private SAF grants are not persisted, and unfinished private staging files are discarded when the private context ends or the process restarts.
- Expanded ADR 0014 and updated architecture/roadmap. Build and runtime verification remain deferred.

- Added engine-neutral renderer termination events and Cefrium 0.23.0 callback mapping.
- Added per-tab renderer recovery state, recorded by the process-owned manager even while Activity listeners are detached. A crashed page is not automatically reloaded, including when its live session is evicted and recreated.
- Added an inline recovery message with an explicit Reload page action. Reload replaces the dead browser session and restores the tab's last known URL.
- Documented manual recovery policy in ADR 0013.
