# ADR 0007: Tabs, profiles, and browser-session lifecycle

**Status:** Accepted for the initial Android implementation  
**Date:** 2026-12-24

## Decision

Separate durable tab/profile metadata from live engine sessions.

### Tabs
- Each tab has a stable app-owned ID, profile ID (for normal tabs), private-mode flag, last known URL/title, and ordering/selection metadata.
- A tab owns at most one live BrowserSession; the session is not the tab's identity or durable state.
- The active tab owns the visible engine surface. Inactive tabs may remain warm only within the session budget.
- Closing a tab closes its live session exactly once and removes its metadata.
- Restoring an evicted tab recreates its session and navigates to its last known URL. The previous renderer, JavaScript heap, form state, media playback, and in-page scroll state are not guaranteed to survive eviction.

### Live-session budget

Use a global maximum of **two live Cefrium browser instances** as the initial resource budget.

- When there are no private tabs, both slots may be used by normal page sessions. The default single-tab mode retains the active tab plus one recently used inactive tab; split mode uses both slots for two simultaneously visible normal tabs.
- Split mode is persisted by normal tab IDs and is restored after Activity/process recreation when both tabs still exist. Each pane has independent navigation and focus; the shared address/navigation controls operate on the focused pane.
- Split mode is unavailable whenever any private tab exists. Opening a private tab first exits split mode and returns to one normal page session.
- While one or more private tabs exist, reserve one slot for a hidden private-context keeper browser. This browser remains open without attaching its surface, keeping Cefrium's shared in-memory incognito context alive while private tabs remain.
- The other slot is available to the currently active private page session. In this mode, inactive private tab sessions are evicted rather than retained warm; they are restored from their last known URL when revisited.
- Create the keeper when the first private tab is opened. Close it only after the final private tab is closed.
- The keeper is not a user-visible tab and must not navigate to user content. It exists only to preserve the shared incognito context lifetime.
- If Cefrium's actual runtime behavior does not support an unattached keeper browser reliably, stop and reassess rather than silently weakening private data continuity.

This policy deliberately trades one warm page slot for private-context continuity. It keeps the total browser-instance budget at two rather than allowing unbounded private sessions. Split mode uses the same two-slot budget only when the private keeper is absent. Validate memory and process behavior on device before release.

### Profiles and private tabs
- Normal tabs reference a named app-owned persistent profile. The default profile is default.
- Different persistent profile IDs map to different engine profile stores. Tabs in the same profile share that profile's cookies and site storage.
- Private tabs do not use a persistent profile ID. They share Cefrium's isolated in-memory incognito context; private tab metadata is session-only and must not be written to normal tab restore storage.
- Closing the last private tab releases the keeper and private context, clearing its in-memory data.
- Deleting a persistent profile requires closing all sessions that use it before asking the engine to delete its profile data.

### Activity and process lifecycle
- A retained browser-workspace owner coordinates tab metadata and live sessions; Activities only attach/detach the visible surface and forward host lifecycle events.
- The keeper has no attached surface and must still receive required host lifecycle calls.
- On Activity recreation, the engine adapter must rebind or move the visible surface to the new Activity when supported. Cefrium currently exposes moveToActivity(Activity) for surface browsers, but marks it experimental; this remains an adapter detail.
- On process death, live Chromium sessions are gone. Restore normal tab metadata and recreate pages from last known URLs. Private tab metadata and the keeper are not restored.
- Forward host pause/resume to live sessions. Close sessions on tab eviction, tab close, profile deletion, or workspace teardown.

## UI direction for tabs

Use a dedicated tab overview:
- Two-column card grid on phones.
- Each card shows a page preview when available, otherwise a restrained site/title placeholder.
- Active tab has a subtle violet selection cue; no glowing card border.
- Close control is small and independently tappable.
- A clearly separated new-tab action and private-tab entry point.
- Normal and private tab contexts remain visibly distinct without changing the overall dark visual language.

## Consequences and known tradeoffs

- While private tabs exist, only one tab page remains live alongside the hidden keeper. Switching tabs may reload the last known URL and lose transient page state.
- Private cookies and site storage survive tab-session eviction as long as at least one private tab remains open and the keeper remains alive.
- Closing the final private tab releases the private context by design.
- The two-instance limit is a starting point, not a measured optimum. Validate memory/process behavior before release.
- This decision defines ownership policy; it does not itself implement the keeper.
