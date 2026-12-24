# ADR 0014: Download destination and lifecycle

- Status: Accepted
- Date: 2026-12-24

## Context

Arcane needs website downloads with a default destination and a per-download destination override. The selected behavior is both: use Arcane's Downloads destination by default, while allowing the user to choose another destination for an individual download.

Cefrium 0.23.0 exposes a per-browser `CefriumDownloadClient` for the initial decision and progress updates, plus profile-level download observation that can continue after the initiating browser closes. The engine callback accepts a filesystem path. Android's Storage Access Framework returns a content URI, not a filesystem path.

## Decision

- Keep Cefrium types inside the Cefrium adapter and expose engine-neutral download request/update events.
- Default downloads to the public Android Downloads collection, grouped under an Arcane folder.
- Offer a per-download destination action that launches Android's document creation picker.
- Download to an app-private staging file first. After completion, publish it through MediaStore for the default destination or copy it to the selected SAF URI.
- Do not request broad storage permissions.
- Track download state independently of the initiating tab so tab eviction or closure does not silently discard an accepted download.
- Keep the initial download manager local; no backend or external service.

## Consequences

The storage bridge must copy the completed staged file into the selected destination. This uses temporary local storage but avoids invalidly passing a content URI to an API that requires a filesystem path. Profile-level observer integration is required for reliable progress after the initiating browser closes and for restoring persistent-profile downloads after process restart.

## Verification

No build or runtime verification is performed during implementation. Verify destination selection, public Downloads publication, progress, cancellation, interrupted downloads, profile observation, and process restart only after all implementation stages are complete.
