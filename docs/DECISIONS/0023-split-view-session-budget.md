# ADR 0023: Split view within the existing browser-session budget

**Status:** Accepted  
**Date:** 2026-12-24

## Context

Arcane Browser limits Cefrium to two live browser instances. Private browsing reserves one instance for the hidden incognito context keeper, leaving one page session. Raising the global limit would increase memory use and weaken the established resource policy.

## Decision

- Split view uses the existing two-instance budget; it does not increase the limit.
- It displays two distinct normal tabs simultaneously. Portrait uses stacked panes; landscape uses side-by-side panes.
- The user focuses a pane through its header. The shared address field, back/forward, reload/stop, and Home controls operate on the focused tab.
- Both panes retain their own profile, navigation state, content-protection preferences, and tab metadata.
- Split-pair IDs are persisted with normal tab metadata and restored only while both referenced tabs still exist.
- Split view is unavailable while any private tab exists. Entering private browsing exits split mode first, releases the second page session, and preserves the private-context keeper policy.
- Long-press tab actions provide split view, close-other-tabs, and tab ordering controls. Closing a split member ends split mode and returns to the remaining selected tab.
- The implementation must not create a third Cefrium browser instance or weaken the private-context keeper.

## Consequences

Split view trades the warm inactive-tab cache for two visible pages. Private tabs retain the existing keeper and single-page-session behavior. The feature remains subject to final memory, renderer, lifecycle, and orientation verification. Optional per-profile Tor routing is outside this decision and remains unimplemented pending a separate security and routing design.
