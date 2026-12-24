# ADR 0014: Download destination and lifecycle

- Status: Accepted
- Date: 2026-12-24

## Context

Arcane needs website downloads with a default destination and a per-download destination override. The selected behavior is both: use Arcane's Downloads destination by default, while allowing the user to choose another destination for an individual download.

Cefrium 0.23.0 exposes a per-browser `CefriumDownloadClient` for the initial decision and progress updates, plus profile-level download observation that can continue after the initiating browser closes. The engine callback accepts a filesystem path. Android's Storage Access Framework returns a content URI, not a filesystem path.

## Decision

- Keep Cefrium types inside the Cefrium adapter and expose engine-neutral download request and profile-record events.
- Default downloads to the public Android Downloads collection, grouped under an Arcane folder.
- Offer a per-download destination action that launches Android's document creation picker.
- Download to an app-specific external-storage staging file first. After completion, publish it through MediaStore for the default destination or copy it to the selected SAF URI. This avoids broad storage permission and keeps large staging files out of the app's internal data partition.
- Do not request broad storage permissions.
- Track download state in an Application-owned coordinator through Cefrium's profile observer, independently of the initiating tab, Activity, or live browser session. Load the persistent profile's download list on process startup so interrupted downloads can be resumed.
- Expose pause, resume, cancel, and remove-from-list actions in the Downloads view.
- Keep private-profile observation and destination metadata in memory only while a private context exists; private download records are not shown in persistent download history. Completed files explicitly saved by the user remain in the selected destination, while unfinished private staging files are discarded when the final private context closes or the process restarts. Do not persist a SAF write grant for private downloads.
- Keep the initial download manager local; no backend or external service.

## Consequences

The storage bridge copies the completed staged file into the selected destination. This uses temporary app-specific external storage but avoids invalidly passing a content URI to an API that requires a filesystem path. The process-owned coordinator observes profile downloads independently of browser lifetime and restores persistent-profile download state after process restart. The UI and adapter remain engine-neutral; Cefrium profile observation and controls are confined to the adapter.

## Verification

No build or runtime verification is performed during implementation. Verify destination selection, public Downloads publication, progress, cancellation, interrupted downloads, profile observation, and process restart only after all implementation stages are complete.
