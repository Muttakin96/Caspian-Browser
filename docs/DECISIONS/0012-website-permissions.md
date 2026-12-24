# ADR 0012 — Website permission policy

**Status:** Accepted  
**Date:** 2026-12-24

## Decision

Arcane uses a three-choice website permission prompt:

- **Allow this time:** grant the current request without storing a site decision.
- **Always allow:** store an allow decision for the requesting origin and each requested permission.
- **Block:** store a block decision for the requesting origin and each requested permission.

A dismissed prompt is denied for that request but does not create a persistent block.

## Scope and storage

- Decisions are scoped to the exact requesting origin, browser profile, and individual permission type.
- Normal-profile decisions are stored in app-private preferences.
- Private-profile decisions are held in process memory only and are cleared when the final private tab closes or the task finishes.
- The More menu exposes a Site permissions view where saved decisions can be changed to Ask every time, Always allow, or Block.
- The application-owned permission model is independent of Cefrium types. Cefrium request and permission enums remain inside the engine adapter.
- A request containing multiple permission types is answered as one request. A stored block for any requested type denies the whole request; otherwise all requested types must be allowed or newly approved before the request is granted.
- Android runtime permissions are a separate prerequisite. For permission requests Cefrium delivers to Arcane, the app asks for required OS permissions only after the user chooses an allow action, and saves Always allow only after those prerequisites succeed. Geolocation is the exception: Arcane offers a separate Location access action in More options because Cefrium refuses the request before the site-level callback unless Android location permission is already granted and device location is enabled.

## Engine constraint

Cefrium 0.23.0 reports website permission requests through `CefriumChromeClient.onPermissionRequest`; unanswered requests can be canceled when the page navigates. Arcane dismisses the corresponding prompt on cancellation.

Cefrium refuses geolocation before delivering the website permission callback when the app lacks coarse/fine location permission or device location is disabled. Therefore, the site-level prompt cannot itself initiate the first Android location permission request. Arcane exposes an explicit Location access action in the More menu to request Android location permission before a site asks. Device location must also be enabled. This preauthorization is separate from the per-origin website prompt.

## Consequences

- Users control first-time website requests and can persist allow/block decisions.
- Normal and private contexts do not share site permission decisions.
- Private decisions survive Activity recreation while the process-owned private context remains alive, but do not survive private-context closure or process death.
- The first implementation covers the prompt, stored decisions, management UI, and Android runtime permission checks for requests that reach the app. Geolocation uses the explicit app-level Location access preauthorization action before a site can reach the per-origin prompt.
- SDK callbacks are experimental and remain isolated inside `engine/cefrium`.
