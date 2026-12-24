# ADR 0011: Preserve private context across tab-session eviction

**Status:** Accepted for initial implementation; runtime verification required  
**Date:** 2026-12-24

## Context

Cefrium's incognito browsers share an in-memory private context. That context is cleared when its final browser closes. The current two-session LRU manager can otherwise evict the final live private browser while private tab metadata remains, silently clearing cookies and site storage.

## Decision

Reserve one of the two allowed Cefrium browser instances as a hidden private-context keeper for as long as at least one private tab exists.

- Create one incognito browser instance when the first private tab is opened.
- Keep it alive without attaching its surface or navigating to user content.
- It must receive required host lifecycle events.
- Use the other browser-instance slot for the currently active tab's page session.
- Evict inactive page sessions and restore them from their last known URL when revisited.
- Close the keeper only after the final private tab is closed.
- Do not persist private tabs or keeper state across process death.

## Tradeoff

This preserves shared private cookies and site storage across page-session eviction, but while private tabs exist only one tab page can remain live. Switching tabs may reload the page and lose transient renderer state. The total browser-instance budget remains two.

## Verification gate

Before enabling this in the UI, verify with the resolved Cefrium 0.23.0 artifact that an unattached incognito browser instance keeps the shared private context alive and survives Activity pause/resume and recreation handling. If not, stop and revise the policy; do not silently permit data loss.

No build or runtime test has been performed for this decision.
