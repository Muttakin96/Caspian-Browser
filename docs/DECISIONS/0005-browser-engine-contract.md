# ADR 0005: Application-owned browser engine contract

**Status:** Accepted for the initial Android implementation  
**Date:** 2026-12-24

## Decision

Define a small application-owned contract before implementing the Cefrium adapter:

- `BrowserEngine` creates a session from an Android Activity, session configuration, and listener.
- `BrowserSession` exposes the engine's rendering View, navigation controls, host pause/resume hooks, and explicit close.
- `BrowserSessionConfiguration` identifies the app-owned profile and private-session intent.
- `BrowserSessionListener` reports navigation state, title, loading progress, and load outcomes.
- `BrowserNavigationState` carries the minimum state needed by browser UI.

No Cefrium class or Chromium implementation type appears in these contracts.

## Rationale

This keeps UI and browser coordination independent of Cefrium's public API while allowing the Android implementation to host its surface-backed View. The contract is intentionally limited to capabilities needed for the first browser shell; permissions, downloads, media, script execution, and engine-specific extensions will be introduced only when their behavior and ownership are designed.

## Consequences

- The current contract is Android-facing because the first platform is Android; it does not claim to be a cross-platform API.
- The adapter must map Cefrium callbacks and lifecycle calls without exposing Cefrium objects.
- The adapter must own and close its native browser resources exactly once.
- Profile IDs are application-owned. The adapter is responsible for mapping them to engine profile objects.
- No browser session is created by the current MainActivity.
- This contract has not been compiled or tested.
