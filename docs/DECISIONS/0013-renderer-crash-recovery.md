# ADR 0013 — Manual renderer crash recovery

**Status:** Accepted  
**Date:** 2026-12-24

## Decision

When Cefrium reports that a page renderer has terminated, Arcane does not reload the page automatically. It records that the affected tab needs recovery and presents an inline recovery state with an explicit **Reload page** action.

The recovery state remains attached to the tab while the user switches tabs. The user can leave the tab untouched, close it, navigate to another address, or explicitly reload it.

## Behavior

- The engine-neutral session listener reports renderer termination without exposing Cefrium types outside the adapter.
- The Cefrium adapter forwards the termination status and process exit code from `CefriumNavigationClient.onRenderProcessTerminated`.
- The process-owned session manager marks the affected tab as needing recovery before forwarding the event to any Activity listener, so Activity recreation does not lose the crash marker.
- The browser surface is hidden and an inline message with a Reload page action is shown for the selected tab.
- Selecting a tab marked for recovery must not trigger a page load.
- When the user chooses Reload page, Arcane closes the dead browser session, clears the recovery marker, creates a fresh session, and loads the tab's last known URL.
- Entering a different address or choosing Home also clears the recovery marker and discards the dead session.
- Normal-tab recovery state is persisted with tab metadata. Private-tab recovery state remains in memory with the private tab and is not restored after process death.

## Rationale

Automatic reload can discard form input, in-page state, or an interrupted transaction. Requiring an explicit action keeps recovery under user control. A per-tab marker prevents a later tab switch or LRU session recreation from silently loading the page.

## Constraints

- This recovers from renderer termination, not a full application-process death.
- Cefrium reports renderer termination on Android 11 and later; Android 10 may not provide a signal for some early renderer deaths.
- The callback and status enum are Cefrium APIs and remain isolated in `engine/cefrium`.
- Runtime behavior and callback ordering remain unverified until the planned implementation stages are complete.
