# ADR 0008: Tab metadata persistence and overview

**Status:** Accepted and implemented in source; runtime verification pending.

## Decision

- Keep tab identity and metadata in an application-owned `TabWorkspace`, retained by the Application for the lifetime of the process.
- Persist normal-tab IDs, profile IDs, last known URLs, titles, ordering, and selected normal-tab identity in private app SharedPreferences.
- Keep private-tab metadata only in process memory. It is not serialized to normal-tab restore storage and is cleared when the browser task finishes or the app process ends.
- Keep engine sessions outside this metadata owner in `BrowserSessionManager`.
- Render the tab overview as a two-column native View grid. Selecting a card selects and activates its tab; close removes the tab and its live session; the two creation actions add normal or private tabs.
- If no normal tab can be restored, create one blank normal tab.

## Consequences and current limits

- Normal-tab metadata survives process death; page state and browser sessions do not.
- Private tabs survive Activity recreation while the process remains alive, but are intentionally cleared on task finish and are not restored after process death.
- The overview currently shows title and last known URL, not a live page thumbnail.
- Tab activation restores the saved URL when a new engine session is required. The manager may evict inactive page sessions under its two-instance budget.
- The browser address field currently submits URL-shaped input; search-query resolution is still pending.
