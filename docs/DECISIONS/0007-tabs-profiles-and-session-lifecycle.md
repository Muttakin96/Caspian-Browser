# ADR 0007: Tabs, profiles, and browser-session lifecycle

**Status:** Accepted for the initial Android implementation  
**Date:** 2026-12-24

## Decision

Separate durable tab/profile metadata from live engine sessions.

### Tabs
- Each tab has a stable app-owned ID, profile ID (for normal tabs), private-mode flag, last known URL/title, and ordering/selection metadata.
- A tab owns at most one live BrowserSession; the session is not the tab's identity or durable state.
- The active tab owns the visible engine surface. Inactive tabs may remain warm only within a strict global session budget.
- Closing a tab closes its live session exactly once and removes its metadata.
- Restoring an evicted tab recreates its session and navigates to its last known URL. The previous renderer, JavaScript heap, form state, media playback, and in-page scroll state are not guaranteed to survive eviction.

### Bounded live-session policy

Start with a global maximum of **two live browser sessions**: the active tab and at most one recently used inactive tab. When a third tab needs a live session, close the least-recently-used inactive session before creating the new one. Never evict the active tab.

This is a conservative starting point because each Cefrium browser is a full Chromium browser and cross-origin frames can add renderer processes. The limit is an application policy, not a Cefrium limitation. Revisit only after device profiling demonstrates a useful memory/latency tradeoff.

### Profiles and private tabs
- Normal tabs reference a named app-owned persistent profile. The default profile is default.
- Different persistent profile IDs map to different engine profile stores. Tabs in the same profile share that profile's cookies and site storage.
- Private tabs do not use a persistent profile ID. They use the engine's isolated in-memory incognito context; private tab metadata is session-only and must not be written to normal tab restore storage.
- Closing the last private tab releases the private context and its in-memory data.
- Deleting a persistent profile requires closing all sessions that use it before asking the engine to delete its profile data.

### Activity and process lifecycle
- A retained browser-workspace owner coordinates tab metadata and live sessions; Activities only attach/detach the visible surface and forward host lifecycle events.
- On Activity recreation, the engine adapter must rebind or move the live surface to the new Activity when supported. Cefrium currently exposes moveToActivity(Activity) for surface browsers, but marks it experimental; this remains an adapter detail, not a Cefrium type in the app-owned contract.
- On process death, live Chromium sessions are gone. Restore normal tab metadata and recreate pages from last known URLs. Do not claim renderer/session continuity across process death.
- Forward host pause/resume to live sessions. Close sessions on tab eviction, tab close, profile deletion, or workspace teardown.

## UI direction for tabs

Use a dedicated tab overview rather than squeezing tab management into a popup:
- Two-column card grid on phones.
- Each card shows a page preview when available, otherwise a restrained site/title placeholder.
- Active tab has a subtle violet selection cue; no glowing card border.
- Close control is small and independently tappable.
- A clearly separated new-tab action and private-tab entry point.
- Normal and private tab contexts remain visibly distinct without changing the overall dark visual language.

## Consequences and known tradeoffs

- At most two pages stay warm initially; switching to a colder tab may reload its last URL and lose transient page state.
- Tab metadata survives process death; active JavaScript execution and renderer memory do not.
- Profile storage remains engine-owned. The app must not copy, edit, or delete Cefrium profile directories directly.
- The session limit must be validated with real memory/process measurements before release.
- This decision defines the ownership contract; it does not implement a session pool or profile manager by itself.
