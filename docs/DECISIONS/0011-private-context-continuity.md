# ADR 0011: Preserve private context across tab-session eviction

**Status:** Implemented in manager source; Cefrium runtime verification required  
**Date:** 2026-12-24

## Context

Cefrium's incognito browsers share an in-memory private context. That context is cleared when its final browser closes. The original two-session LRU manager could otherwise evict the final live private browser while private tab metadata remained, silently clearing cookies and site storage.

## Decision

Reserve one of the two allowed Cefrium browser instances as a hidden private-context keeper for as long as at least one private tab exists.

- Create one incognito browser instance when the first private tab is opened, before creating its page session.
- Keep it alive without attaching its surface or navigating to user content.
- It receives host pause/resume and detach events.
- Use the other browser-instance slot for the currently active tab page.
- Evict inactive page sessions and restore them from their last known URLs when revisited.
- Close the keeper only after the final private tab's page session has closed.
- Do not persist private tabs or keeper state across process death.

## Tradeoff

This preserves shared private cookies and site storage across page-session eviction, but while private tabs exist only one tab page remains live. Switching tabs may reload the page and lose transient renderer state. The total default browser-instance budget remains two.

## Source implementation

`BrowserSessionManager` now owns the keeper separately from tab sessions, creates it through the engine-neutral `BrowserEngine` contract with a private configuration and no-op listener, detaches its surface immediately, reserves one page-session slot, and includes it in lifecycle forwarding and live-session accounting. Synchronization also rebinds the detached keeper to a recreated Activity by briefly attaching and detaching its surface. Callers must synchronize keeper presence with `TabWorkspace`; the final private page session must close before the keeper is released.

## Verification gate

Before enabling this in the UI, verify with the resolved Cefrium 0.23.0 artifact that an unattached incognito browser instance keeps the shared private context alive and survives Activity pause/resume and recreation handling. If not, stop and revise the policy; do not silently permit data loss.

The source has not been compiled against the resolved artifact. No build or runtime test has been performed.
