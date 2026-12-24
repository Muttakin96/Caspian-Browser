# Changelog

## 2026-12-24

- Added engine-neutral download request/update models and connected Cefrium 0.23.0 per-browser download callbacks through the adapter/session manager. Destination handling and the download manager UI remain in progress.
- Recorded the approved default Downloads destination plus per-download Android document picker behavior in ADR 0014. Downloads are staged before publishing to MediaStore or a selected SAF URI; no broad storage permission is planned.

- Added engine-neutral renderer termination events and Cefrium 0.23.0 callback mapping.
- Added per-tab renderer recovery state, recorded by the process-owned manager even while Activity listeners are detached. A crashed page is not automatically reloaded, including when its live session is evicted and recreated.
- Added an inline recovery message with an explicit Reload page action. Reload replaces the dead browser session and restores the tab's last known URL.
- Documented manual recovery policy in ADR 0013.
