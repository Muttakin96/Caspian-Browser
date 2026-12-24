# Changelog

## 2026-12-24

- Added independent per-profile customization selection, three appearance palettes, optional custom accent color, Home shortcut visibility, and compact toolbar spacing. These settings do not alter the profile selected for new tabs. Recorded the scope in ADR 0018. Initial runtime palette application covers the main browser shell; full surface coverage and verification remain pending.

- Added a shared native-View motion foundation for browser/tab screen transitions and Settings entrance, using restrained fade/scale motion and respecting the system animator setting. Motion polish remains in progress; no builds or tests run.
\n\n## 2026-12-24\n\n- Added profile management to Settings: create, rename, select the profile inherited by new normal tabs, and delete unused profiles. Existing tabs retain their assigned profile; the built-in Default profile is protected.\n- Scoped search-provider preferences and download tracking/history to persistent profiles.\n- Profile deletion removes Cefrium-owned data through its public API plus Arcane bookmarks, history, permissions, and search preferences. Deletion is blocked while tabs or active downloads use the profile; Cefrium may defer engine-data removal until the next process start if that profile was already opened.\n- Added ADR 0016. Source-only implementation; builds and tests remain deferred until all planned stages are complete.\n\n- Closed the remaining Stage 3 tab-restore implementation gap by documenting the exact metadata restored and the transient browser state intentionally not guaranteed across eviction or process death. No build or tests run; verification remains deferred until all stages are implemented.

- Hardened normal-tab metadata restoration to skip malformed entries and duplicate or missing tab IDs while retaining other valid saved tabs.

- Extended private-tab exit handling to return to the previously selected normal tab when the final private tab closes or the browser task finishes, provided that normal tab still exists.

- Preserved the last selected normal tab when a private tab becomes active. Private selection remains memory-only, while process restoration can return to the previous normal tab. Source-only change; verification remains deferred.

# Changelog

## 2026-12-24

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
