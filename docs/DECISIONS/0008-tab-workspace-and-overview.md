# ADR 0008: Tab metadata persistence and overview

**Status:** Accepted and implemented in the initial workspace/UI slice.

## Decision

- Keep tab identity and metadata in an application-owned `TabWorkspace`, retained by the Application for the lifetime of the process.
- Persist normal-tab IDs, profile IDs, last known URLs, titles, ordering, and selected normal-tab identity in private app SharedPreferences.
- Keep private-tab metadata only in process memory. It is not serialized to normal-tab restore storage and is lost when the app process ends.
- Keep engine sessions outside this metadata owner. This implementation does not create, restore, or evict engine sessions.
- Render the tab overview as a two-column native View grid. Selecting a card selects its tab metadata; close removes that tab; the two creation actions add normal or private tabs.
- If no normal tab can be restored, create one blank normal tab.

## Consequences and current limits

- Normal tab metadata survives process death; page state and browser sessions do not.
- Private tabs survive Activity recreation while the process remains alive, but are intentionally not restored after process death.
- The overview currently shows title and last known URL, not a live page thumbnail.
- Selecting a tab currently changes workspace selection only. Browser rendering/navigation is still pending the engine adapter.
- The two-live-session budget and LRU eviction remain future work; no live sessions exist yet.
